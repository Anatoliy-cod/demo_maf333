package org.example.demomaf.services;

import org.example.demomaf.Repositorion.ChatMessageRepository;
import org.example.demomaf.Repositorion.PlayerInGameRepository;
import org.example.demomaf.dto.PlayerInfo;
import org.example.demomaf.model.*;
import org.example.demomaf.Repositorion.GameActionRepository;
import org.example.demomaf.Repositorion.GameRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class GameService {

    private final GameRepository gameRepository;
    private final PlayerInGameRepository playerInGameRepository;
    private final GameActionRepository gameActionRepository;
    private final ChatMessageRepository chatMessageRepository;

    public GameService(GameRepository gameRepository,
                       PlayerInGameRepository playerInGameRepository,
                       GameActionRepository gameActionRepository,
                       ChatMessageRepository chatMessageRepository) {
        this.gameRepository = gameRepository;
        this.playerInGameRepository = playerInGameRepository;
        this.gameActionRepository = gameActionRepository;
        this.chatMessageRepository = chatMessageRepository;
    }

    @Transactional
    public Game createGame(String name, int maxPlayers, Gamer creator) {
        Game game = new Game(name, maxPlayers, creator);
        PlayerInGame pig = new PlayerInGame(creator, game);
        game.getPlayers().add(pig);
        return gameRepository.save(game);
    }

    public List<Game> getWaitingGames() {
        return gameRepository.findByStatus(GameStatus.WAITING);
    }

    public Game getGameById(Long id) {
        Optional<Game> opt = gameRepository.findById(id);
        if (opt.isEmpty()) {
            throw new RuntimeException("Game not found");
        }
        return opt.get();
    }

    @Transactional
    public void joinGame(Long gameId, Gamer gamer) {
        Game game = getGameById(gameId);

        if (game.getStatus() != GameStatus.WAITING) {
            throw new RuntimeException("Гра вже почалася або завершилася");
        }

        if (game.getPlayers().size() >= game.getMaxPlayers()) {
            throw new RuntimeException("Гра вже повна");
        }

        boolean alreadyIn = false;
        for (PlayerInGame p : game.getPlayers()) {
            if (p.getGamer().getId().equals(gamer.getId())) {
                alreadyIn = true;
                break;
            }
        }
        if (alreadyIn) {
            throw new RuntimeException("Ви вже в цій грі");
        }

        PlayerInGame pig = new PlayerInGame(gamer, game);
        game.getPlayers().add(pig);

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

        game.getPlayers().remove(playerToRemove);
        playerInGameRepository.delete(playerToRemove);

        if (game.getCreator().getId().equals(gamer.getId())) {
            if (game.getPlayers().isEmpty()) {
                gameRepository.delete(game);
                return;
            } else {
                game.setCreator(game.getPlayers().get(0).getGamer());
            }
        }

        gameRepository.save(game);
    }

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

    public int getAliveCount(Game game) {
        int count = 0;
        for (PlayerInGame pig : game.getPlayers()) {
            if (pig.isAlive()) {
                count++;
            }
        }
        return count;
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

            List<GameAction> existingChecks = gameActionRepository.findByGameIdAndActionTypeAndActor(game.getId(), "CHECK", actorPig);
            if (!existingChecks.isEmpty()) {
                throw new RuntimeException("Ви вже перевіряли цієї ночі");
            }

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




    @Transactional
    public void processDayVote(Game game) {
        List<GameAction> votes = gameActionRepository.findByGameIdAndActionType(game.getId(), "VOTE");
        if (votes.isEmpty()) {
            return;
        }

        PlayerInGame eliminated = null;
        int maxVotes = 0;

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
            sendSystemMessage(game.getId(), eliminated.getGamer().getLogin() + " вигнаний голосуванням.");
            checkVictory(game);
        }

        gameActionRepository.deleteAll(votes);
    }

    @Transactional
    public void processNightActions(Game game) {
        List<GameAction> kills = gameActionRepository.findByGameIdAndActionType(game.getId(), "KILL");
        List<GameAction> heals = gameActionRepository.findByGameIdAndActionType(game.getId(), "HEAL");
        List<GameAction> checks = gameActionRepository.findByGameIdAndActionType(game.getId(), "CHECK");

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
            String result = check.getResult();
            String targetName = check.getTarget().getGamer().getLogin();
            String message;
            if (result.equals("MAFIA")) {
                message = "Шериф перевірив " + targetName + ": він мафія";
            } else {
                message = "Шериф перевірив " + targetName + ": він мирний";
            }
            sendSystemMessage(game.getId(), message);
        }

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
            sendSystemMessage(game.getId(), "Гра завершена! Мирні перемогли!");
            gameRepository.save(game);
            return true;
        } else if (mafiaCount >= citizenCount) {
            game.setStatus(GameStatus.FINISHED);
            game.setWinner("MAFIA");
            sendSystemMessage(game.getId(), "Гра завершена! Мафія перемогла!");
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
            sendSystemMessage(game.getId(), "Час обговорення закінчився. Розпочато голосування!");
        } else if (currentPhase == GamePhase.DAY_VOTE) {
            processDayVote(game);
            if (game.getStatus() == GameStatus.FINISHED) {
                return;
            }
            game.setPhase(GamePhase.NIGHT_TALK);
            sendSystemMessage(game.getId(), "День закінчився. Настає ніч. Мафія прокидається...");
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