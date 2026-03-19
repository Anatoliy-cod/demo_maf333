package org.example.demomaf.services;

import org.example.demomaf.Repositorion.ChatMessageRepository;
import org.example.demomaf.Repositorion.PlayerInGameRepository;
import org.example.demomaf.dto.PlayerInfo;
import org.example.demomaf.model.*;
import org.example.demomaf.repo.GameActionRepository;
import org.example.demomaf.repo.GameRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class GameService {
    // говорим что без репощиториев код не работает
    private final GameRepository gameRepository;
    private final PlayerInGameRepository playerInGameRepository;
    private final GameActionRepository gameActionRepository;
    private final ChatMessageRepository chatMessageRepository;
    //добавляем обьекты репозиториев что бы пользоватся их методами
    public GameService(GameRepository gameRepository,
                       PlayerInGameRepository playerInGameRepository,
                       GameActionRepository gameActionRepository,
                       ChatMessageRepository chatMessageRepository) {
        this.gameRepository = gameRepository;
        this.playerInGameRepository = playerInGameRepository;
        this.gameActionRepository = gameActionRepository;
        this.chatMessageRepository = chatMessageRepository;
    }
    //метод создания игры
    @Transactional
    public Game createGame(String name, int maxPlayers, Gamer creator) {//метод принимает от фронтенда
        //имя количество игроков и креатора
        Game game = new Game(name, maxPlayers, creator);//создается новая игра в бд
        PlayerInGame pig = new PlayerInGame(creator, game);//создается новый игрок в игре в бд
        game.getPlayers().add(pig);//ТУТ ПОВЫШЕНОЕ ВНИМЕНИЕ
        return gameRepository.save(game);//сохранить игру
    }
    //game.getPlayers() возвращает список (List<PlayerInGame>), который находится
    // внутри объекта Game и представляет всех игроков, участвующих в этой игре.

    //add(pig) добавляет в этот список нового игрока — объект PlayerInGame,
    // который мы только что создали, связав создателя (creator) с игрой (game).

    public List<Game> getWaitingGames() {
        return gameRepository.findByStatus(GameStatus.WAITING);
    }
    //метод возвращает игру по ид
    public Game getGameById(Long id) {
        Optional<Game> opt = gameRepository.findById(id);
        if (opt.isEmpty()) {
            throw new RuntimeException("Game not found");
        }
        return opt.get();
    }

    @Transactional
    public void joinGame(Long gameId, Gamer gamer) { //метод присоеденения к игре
        //принимает ид игры и  оббект геймера
        Game game = getGameById(gameId);//получить обьект игры по ид

        if (game.getStatus() != GameStatus.WAITING) {
            throw new RuntimeException("Гра вже почалася або завершилася");
        }//если статус не вейтинг выкинуть ошибку





        if (game.getPlayers().size() >= game.getMaxPlayers()) {
            throw new RuntimeException("Гра вже повна");
        }//если игроков больше чем количемтво игроков или равно сказать что игра полная


//этот цыкл проверяет не пытается ли присоеденится игрок к игре в которой он уже присоеденен
        boolean alreadyIn = false;//по умочанию ты не в игре
        for (PlayerInGame p : game.getPlayers()) {//тут проверь меня я так понимаю взять лист игроков в игре
            //для конкретной игры и взять всех игроков  этой игре
            if (p.getGamer().getId().equals(gamer.getId())) {//если ид игрока в игре совпадает с чем? обьясни как работает метож
                alreadyIn = true;
                break; // можна вийти з циклу, бо вже знайшли
            }
        }
        if (alreadyIn) {
            throw new RuntimeException("Ви вже в цій грі");
        }


        PlayerInGame pig = new PlayerInGame(gamer, game);// создать обьект плеер ин гейм
        game.getPlayers().add(pig);//добавить плеер ин гейма в бд

        if (game.getPlayers().size() == game.getMaxPlayers()) {
            assignRoles(game);
            game.setStatus(GameStatus.ACTIVE);
            game.setPhase(GamePhase.DAY_TALK);

        }
    }

    @Transactional
    public void leaveGame(Long gameId, Gamer gamer) {
        Game game = getGameById(gameId);

        if (game.getStatus() != GameStatus.WAITING) {
            throw new RuntimeException("Не можна вийти з гри, яка вже почалася");
        }

        PlayerInGame playerToRemove = null;
        for (PlayerInGame player : game.getPlayers()) {
            if (player.getGamer().getId().equals(gamer.getId())) {
                playerToRemove = player;
                break;
            }
        }

        if (playerToRemove == null) {
            throw new RuntimeException("Вас немає в цій грі");
        }

        game.getPlayers().remove(playerToRemove);//видаляє знайдений запис зі списку гравців усередині об'єкта
        // Game. Це потрібно для узгодженості об'єктної моделі.
        playerInGameRepository.delete(playerToRemove);//playerInGameRepository.delete(playerToRemove) – фізично видаляє
        // запис із таблиці players_in_game у базі даних.


        //Обробка випадку, коли виходить творець гри
        if (game.getCreator().getId().equals(gamer.getId())) {
            if (game.getPlayers().isEmpty()) {
                gameRepository.delete(game);
                return;
            } else {
                game.setCreator(game.getPlayers().get(0).getGamer());
                //кщо інші гравці є, то призначаємо нового творця – першого гравця зі списку:
            }
        }

        gameRepository.save(game);
    }
    //ТУТ огромные вопросы!
    //этот метод нужен что бы в руме сдева показывать всех инроков их имя живи они или нет. креаторы или нет
    public List<PlayerInfo> getPlayersInfo(Game game, Gamer currentGamer) {
        List<PlayerInfo> result = new ArrayList<>();
        for (PlayerInGame pig : game.getPlayers()) {
            PlayerInfo info = new PlayerInfo();
            info.setId(pig.getGamer().getId());
            info.setName(pig.getGamer().getLogin());
            info.setAlive(pig.isAlive());
            info.setCreator(pig.getGamer().getId().equals(game.getCreator().getId()));
            result.add(info);
        }
        return result;
    }

    public int getAliveCount(Game game) {//на вход метод принимает игру
        int count = 0;//сначал каунт установлен 0
        for (PlayerInGame pig : game.getPlayers()) {//для кожного обьекта плеер ин гейма списка плеер ин гейм(гетплеерс)
            //поле выще это взять каждого плеер ин гейма :для каждого игрока в игре
            if (pig.isAlive()) {//если он живой увеличить счетчик
                count++;
            }
        }
        return count;//вернуть сколько осталосб живих
    }

    public String getPlayerRole(Game game, Gamer gamer) {
        for (PlayerInGame pig : game.getPlayers()) {
            if (pig.getGamer().getId().equals(gamer.getId())) {
                if (!pig.isAlive()) {
                    return "МЕРТВИЙ";
                }
                if (pig.getRole() != null) {
                    return pig.getRole();
                } else {
                    return "невідомо";
                }
            }
        }
        return "невідомо";
    }
//еревірка: цикл проходить по всіх записах, шукаючи той, де pig.getGamer().getId() збігається з gamer.getId().
// Якщо знайдено, метод одразу повертає значення pig.isAlive().
    public boolean isPlayerAlive(Game game, Gamer gamer) {
        for (PlayerInGame pig : game.getPlayers()) {
            if (pig.getGamer().getId().equals(gamer.getId())) {
                return pig.isAlive();
            }
        }
        return false;
    }

    @Transactional
    public void performAction(Long gameId, Gamer actor, String action, Long targetId) {
        Game game = getGameById(gameId);

        // Пошук actorPig циклом
        PlayerInGame actorPig = null;
        for (PlayerInGame p : game.getPlayers()) {
            if (p.getGamer().getId().equals(actor.getId())) {
                actorPig = p;
                break;
            }
        }
        if (actorPig == null) {
            throw new RuntimeException("Гравець не в цій грі");
        }

        if (!actorPig.isAlive()) {
            throw new RuntimeException("Мертві не можуть діяти");
        }

        if (action.equals("vote")) {
            if (game.getPhase() != GamePhase.DAY_VOTE) {
                throw new RuntimeException("Голосувати можна тільки під час фази голосування");
            }
            // Пошук targetPig циклом
            PlayerInGame targetPig = null;
            for (PlayerInGame p : game.getPlayers()) {
                if (p.getGamer().getId().equals(targetId)) {
                    targetPig = p;
                    break;
                }
            }
            if (targetPig == null) {
                throw new RuntimeException("Ціль не знайдена");
            }
            GameAction voteAction = new GameAction(game, actorPig, targetPig, "VOTE");
            gameActionRepository.save(voteAction);

        } else if (action.equals("kill")) {
            if (!"MAFIA".equals(actorPig.getRole()) && !"DON".equals(actorPig.getRole())) {
                throw new RuntimeException("Тільки мафія може вбивати");
            }
            if (game.getPhase() != GamePhase.NIGHT_ACTION) {
                throw new RuntimeException("Вбивати можна тільки під час нічних дій");
            }
            // Пошук targetPig циклом
            PlayerInGame targetPig = null;
            for (PlayerInGame p : game.getPlayers()) {
                if (p.getGamer().getId().equals(targetId)) {
                    targetPig = p;
                    break;
                }
            }
            if (targetPig == null) {
                throw new RuntimeException("Ціль не знайдена");
            }
            if (!targetPig.isAlive()) {
                throw new RuntimeException("Ціль вже мертва");
            }
            GameAction killAction = new GameAction(game, actorPig, targetPig, "KILL");
            gameActionRepository.save(killAction);

        } else if (action.equals("check")) {
            if (!"SHERIFF".equals(actorPig.getRole())) {
                throw new RuntimeException("Тільки шериф може перевіряти");
            }
            if (game.getPhase() != GamePhase.NIGHT_ACTION) {
                throw new RuntimeException("Перевіряти можна тільки під час нічних дій");
            }

            // Перевірка, чи шериф уже робив перевірку цієї ночі
            List<GameAction> existingChecks = gameActionRepository.findByGameIdAndActionTypeAndActor(game.getId(), "CHECK", actorPig);
            if (!existingChecks.isEmpty()) {
                throw new RuntimeException("Ви вже перевіряли цієї ночі");
            }

            // Пошук targetPig циклом
            PlayerInGame targetPig = null;
            for (PlayerInGame p : game.getPlayers()) {
                if (p.getGamer().getId().equals(targetId)) {
                    targetPig = p;
                    break;
                }
            }
            if (targetPig == null) {
                throw new RuntimeException("Ціль не знайдена");
            }

            String result;
            if ("MAFIA".equals(targetPig.getRole()) || "DON".equals(targetPig.getRole())) {
                result = "MAFIA";
            } else {
                result = "CITIZEN";
            }

            GameAction checkAction = new GameAction(game, actorPig, targetPig, "CHECK");
            checkAction.setResult(result);
            gameActionRepository.save(checkAction);

        } else if (action.equals("heal")) {
            if (!"DOCTOR".equals(actorPig.getRole())) {
                throw new RuntimeException("Тільки лікар може лікувати");
            }
            if (game.getPhase() != GamePhase.NIGHT_ACTION) {
                throw new RuntimeException("Лікувати можна тільки під час нічних дій");
            }
            // Пошук targetPig циклом
            PlayerInGame targetPig = null;
            for (PlayerInGame p : game.getPlayers()) {
                if (p.getGamer().getId().equals(targetId)) {
                    targetPig = p;
                    break;
                }
            }
            if (targetPig == null) {
                throw new RuntimeException("Ціль не знайдена");
            }
            GameAction healAction = new GameAction(game, actorPig, targetPig, "HEAL");
            gameActionRepository.save(healAction);
        }
    }
    //тут тоже желательно подробно разобрать как работает
    @Transactional
    public void processDayVote(Game game) {
        List<GameAction> votes = gameActionRepository.findByGameIdAndActionType(game.getId(), "VOTE");
        if (votes.isEmpty()) {
            return;
        }


        PlayerInGame eliminated = null;
        int maxVotes = 0;

        // Для кожного гравця рахуємо, скільки разів його обрали
        for (PlayerInGame player : game.getPlayers()) {
            int count = 0;
            for (GameAction vote : votes) {
                if (vote.getTarget().equals(player)) {
                    count++;
                }
            }
            if (count > maxVotes) {
                maxVotes = count;
                eliminated = player;
            }
        }

        if (eliminated != null) {
            eliminated.setAlive(false);
            playerInGameRepository.saveAndFlush(eliminated);
            sendSystemMessage(game.getId(), eliminated.getGamer().getLogin() + " виггнаний голосуванням.");
            checkVictory(game);
        }

        gameActionRepository.deleteAll(votes);
    }

    @Transactional
    public void processNightActions(Game game) {
        List<GameAction> kills = gameActionRepository.findByGameIdAndActionType(game.getId(), "KILL");
        List<GameAction> heals = gameActionRepository.findByGameIdAndActionType(game.getId(), "HEAL");
        List<GameAction> checks = gameActionRepository.findByGameIdAndActionType(game.getId(), "CHECK");

        // Обробка вбивств
        for (GameAction kill : kills) {
            boolean isHealed = false;
            for (GameAction heal : heals) {
                if (heal.getTarget().getId().equals(kill.getTarget().getId())) {
                    isHealed = true;
                    break;
                }
            }
            if (!isHealed) {
                kill.getTarget().setAlive(false);
                playerInGameRepository.save(kill.getTarget());
                sendSystemMessage(game.getId(), kill.getTarget().getGamer().getLogin() + " вбито вночі.");
            }
        }

        for (GameAction check : checks) {
            String result = check.getResult(); // "MAFIA" або "CITIZEN"
            String targetName = check.getTarget().getGamer().getLogin();
            String message;
            if (result.equals("MAFIA")) {
                message = "Шериф перевірив " + targetName + ": він мафія";
            } else {
                message = "Шериф перевірив " + targetName + ": він мирний";
            }
            sendSystemMessage(game.getId(), message);
        }
        // Видаляємо всі нічні дії
        gameActionRepository.deleteAll(kills);
        gameActionRepository.deleteAll(heals);
        gameActionRepository.deleteAll(checks);

        checkVictory(game);
    }

    @Transactional
    public boolean checkVictory(Game game) {
        List<PlayerInGame> players = game.getPlayers();
        int aliveCount = 0;
        int mafiaCount = 0;

        for (PlayerInGame p : players) {
            if (p.isAlive()) {
                aliveCount++;
                String role = p.getRole();
                if ("MAFIA".equals(role) || "DON".equals(role)) {
                    mafiaCount++;
                }
            }
        }

        int citizenCount = aliveCount - mafiaCount;

        if (mafiaCount == 0) {
            game.setStatus(GameStatus.FINISHED);
            game.setWinner("CITIZEN");
            sendSystemMessage(game.getId(), " Гра завершена! Мирні перемогли!");
            gameRepository.save(game);
            return true;
        } else if (mafiaCount >= citizenCount) {
            game.setStatus(GameStatus.FINISHED);
            game.setWinner("MAFIA");
            sendSystemMessage(game.getId(), " Гра завершена! Мафія перемогла!");
            gameRepository.save(game);
            return true;
        }
        return false;
    }

    private void sendSystemMessage(Long gameId, String text) {
        Game game = getGameById(gameId);
        ChatMessage message = new ChatMessage(game, null, text);
        chatMessageRepository.save(message);
    }

    @Transactional
    public void advancePhase(Game game) {
        GamePhase currentPhase = game.getPhase();
        if (currentPhase == GamePhase.DAY_TALK) {
            game.setPhase(GamePhase.DAY_VOTE);
            sendSystemMessage(game.getId(), "Час обговорення закінчився. Розпочато голосування!!!!");
        } else if (currentPhase == GamePhase.DAY_VOTE) {
            processDayVote(game);
            if (game.getStatus() == GameStatus.FINISHED) {
                return;
            }
            game.setPhase(GamePhase.NIGHT_TALK);
            sendSystemMessage(game.getId(), "День закінчився. Настає ніч.... І мафія прокидається...");
        } else if (currentPhase == GamePhase.NIGHT_TALK) {
            game.setPhase(GamePhase.NIGHT_ACTION);
            sendSystemMessage(game.getId(), "Мафія, час зробити свій вибір!");
        } else if (currentPhase == GamePhase.NIGHT_ACTION) {
            processNightActions(game);
            if (game.getStatus() == GameStatus.FINISHED) {
                return;
            }
            game.setPhase(GamePhase.DAY_TALK);
            sendSystemMessage(game.getId(), "Ніч закінчилася. Настав день. Мешканці прокидаються.");
        }
    }

    private void assignRoles(Game game) {
        List<PlayerInGame> players = game.getPlayers();
        int playerCount = players.size();
        List<String> roles = new ArrayList<>();

        switch (playerCount) {
            case 6:
                roles.addAll(Arrays.asList("MAFIA", "MAFIA", "SHERIFF", "CITIZEN", "CITIZEN", "CITIZEN"));
                break;
            case 7:
                roles.addAll(Arrays.asList("MAFIA", "MAFIA", "SHERIFF", "DOCTOR", "CITIZEN", "CITIZEN", "CITIZEN"));
                break;
            case 8:
                roles.addAll(Arrays.asList("MAFIA", "MAFIA", "DON", "SHERIFF", "DOCTOR", "CITIZEN", "CITIZEN", "CITIZEN"));
                break;
            case 9:
                roles.addAll(Arrays.asList("MAFIA", "MAFIA", "DON", "SHERIFF", "DOCTOR", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN"));
                break;
            case 10:
                roles.addAll(Arrays.asList("MAFIA", "MAFIA", "MAFIA", "SHERIFF", "DOCTOR", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN"));
                break;
            case 11:
                roles.addAll(Arrays.asList("MAFIA", "MAFIA", "MAFIA", "SHERIFF", "DOCTOR", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN"));
                break;
            case 12:
                roles.addAll(Arrays.asList("MAFIA", "MAFIA", "MAFIA", "DON", "SHERIFF", "DOCTOR", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN"));
                break;
            case 13:
                roles.addAll(Arrays.asList("MAFIA", "MAFIA", "MAFIA", "DON", "SHERIFF", "DOCTOR", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN"));
                break;
            case 14:
                roles.addAll(Arrays.asList("MAFIA", "MAFIA", "MAFIA", "MAFIA", "SHERIFF", "DOCTOR", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN"));
                break;
            case 15:
                roles.addAll(Arrays.asList("MAFIA", "MAFIA", "MAFIA", "MAFIA", "CITIZEN", "SHERIFF", "DOCTOR", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN"));
                break;
            case 16:
                roles.addAll(Arrays.asList("MAFIA", "MAFIA", "MAFIA", "DON", "CITIZEN", "SHERIFF", "DOCTOR", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN", "CITIZEN"));
                break;
            default:
                throw new RuntimeException("Неідтримувана кількість гравців: " + playerCount);
        }

        Collections.shuffle(roles);
        for (int i = 0; i < players.size(); i++) {
            players.get(i).setRole(roles.get(i));
        }
    }
    @Transactional(readOnly = true)
    public List<Game> findAllGames() {
        return gameRepository.findAll();
    }

    @Transactional
    public void finishGame(Long gameId) {
        Game game = getGameById(gameId);
        game.setStatus(GameStatus.FINISHED);
        game.setWinner("ADMIN_FINISHED");
        gameRepository.save(game);
    }

}