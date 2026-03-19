package org.example.demomaf.controllers;

import org.example.demomaf.dto.ChatMessageDTO;
import org.example.demomaf.dto.PlayerInfo;
import org.example.demomaf.model.Game;
import org.example.demomaf.model.GameStatus;
import org.example.demomaf.model.Gamer;
import org.example.demomaf.services.ChatService;
import org.example.demomaf.services.GameService;
import org.example.demomaf.services.GamerService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class GameController {

    private final GameService gameService;
    private final GamerService gamerService;
    private final ChatService chatService;

    public GameController(GameService gameService, GamerService gamerService, ChatService chatService) {
        this.gameService = gameService;
        this.gamerService = gamerService;
        this.chatService = chatService;
    }

    @GetMapping("/create-game")
    public String showCreateForm() {
        return "create-game";
    }

    @PostMapping("/create-game")
    public String createGame(@RequestParam String name,
                             @RequestParam int maxPlayers,
                             @AuthenticationPrincipal UserDetails currentUser) {
        Gamer creator = gamerService.findByLogin(currentUser.getUsername());
        Game game = gameService.createGame(name, maxPlayers, creator);
        return "redirect:/game/" + game.getId();
    }

    @GetMapping("/game/{id}")
    public String showGame(@PathVariable Long id,
                           @AuthenticationPrincipal UserDetails currentUser,
                           Model model) {
        Game game = gameService.getGameById(id);
        Gamer currentGamer = gamerService.findByLogin(currentUser.getUsername());

        List<PlayerInfo> players = gameService.getPlayersInfo(game, currentGamer);
        List<ChatMessageDTO> messages = chatService.getLastMessages(game.getId(), 50);
        // тут вопрос нужна ли ета шляпа что выще
        long aliveCount = gameService.getAliveCount(game);
        String role = gameService.getPlayerRole(game, currentGamer);
        boolean isCurrentGamerAlive = gameService.isPlayerAlive(game, currentGamer);

        long remainingSeconds = 0;
        if (game.getPhaseEndTime() != null) {

            //с ендтаймом времени огромнейшое внимани!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
            remainingSeconds = java.time.Duration.between(LocalDateTime.now(), game.getPhaseEndTime()).getSeconds();
            if (remainingSeconds < 0) remainingSeconds = 0;

            model.addAttribute("isCreator", game.getCreator().getId().equals(currentGamer.getId()));
        }

        model.addAttribute("game", game);
        model.addAttribute("players", players);
        model.addAttribute("messages", messages);
        model.addAttribute("aliveCount", aliveCount);
        model.addAttribute("phase", game.getPhase() != null ? game.getPhase().toString() : "DAY");
        model.addAttribute("timer", remainingSeconds);
        model.addAttribute("currentRole", role);
        model.addAttribute("currentGamerAlive", isCurrentGamerAlive);
        model.addAttribute("gameFinished", game.getStatus() == GameStatus.FINISHED);
        model.addAttribute("winner", game.getWinner());

        return "room";
    }

    @PostMapping("/game/{id}/chat")
    public String sendMessage(@PathVariable Long id,
                              @RequestParam String text,
                              @AuthenticationPrincipal UserDetails currentUser) {
        Gamer sender = gamerService.findByLogin(currentUser.getUsername());
        chatService.sendMessage(id, sender, text);
        return "redirect:/game/" + id;
    }

    @PostMapping("/game/{id}/join")
    public String joinGame(@PathVariable Long id,
                           @AuthenticationPrincipal UserDetails currentUser) {
        Gamer gamer = gamerService.findByLogin(currentUser.getUsername());
        try {
            gameService.joinGame(id, gamer);
        } catch (RuntimeException e) {
            // Ігноруємо помилку (наприклад, гравець вже в грі)
        }
        return "redirect:/game/" + id;
    }

    @PostMapping("/game/{id}/leave")
    public String leaveGame(@PathVariable Long id,
                            @AuthenticationPrincipal UserDetails currentUser) {
        Gamer gamer = gamerService.findByLogin(currentUser.getUsername());
        gameService.leaveGame(id, gamer);
        return "redirect:/home";
    }

    @PostMapping("/game/{id}/action")
    public String performAction(@PathVariable Long id,
                                @RequestParam String action,
                                @RequestParam(required = false) Long targetId,
                                @AuthenticationPrincipal UserDetails currentUser) {
        Gamer actor = gamerService.findByLogin(currentUser.getUsername());
        try {
            gameService.performAction(id, actor, action, targetId);
        } catch (RuntimeException e) {
            // Можна додати логування або ігнорувати
        }
        return "redirect:/game/" + id;
    }

    @PostMapping("/game/{id}/next-phase")
    public String nextPhase(@PathVariable Long id,
                            @AuthenticationPrincipal UserDetails currentUser) {
        Game game = gameService.getGameById(id);
        Gamer gamer = gamerService.findByLogin(currentUser.getUsername());

        // Перевіряємо, чи поточний гравець є творцем (навіть якщо мертвий)
        if (!game.getCreator().getId().equals(gamer.getId())) {
            return "redirect:/game/" + id;

        }

        gameService.advancePhase(game);
        return "redirect:/game/" + id;
    }
}