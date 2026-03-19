package org.example.demomaf.controllers;

import org.example.demomaf.dto.ChatMessageDTO;
import org.example.demomaf.model.Game;
import org.example.demomaf.model.Gamer;
import org.example.demomaf.services.ChatService;
import org.example.demomaf.services.GameService;
import org.example.demomaf.services.GamerService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/game/{gameId}/chat")
public class ChatController {

    private final ChatService chatService;
    private final GamerService gamerService;
    private final GameService gameService;

    public ChatController(ChatService chatService, GamerService gamerService, GameService gameService) {
        this.chatService = chatService;
        this.gamerService = gamerService;
        this.gameService = gameService;
    }

    // Отримання нових повідомлень
    @GetMapping
    public List<ChatMessageDTO> getMessages(@PathVariable Long gameId,
                                            @RequestParam(required = false, defaultValue = "0") Long afterId) {
        return chatService.getMessages(gameId, afterId);
    }

    // Відправка повідомлення
    @PostMapping
    public void sendMessage(@PathVariable Long gameId,
                            @RequestParam String text,
                            @AuthenticationPrincipal UserDetails currentUser) {
        Gamer sender = gamerService.findByLogin(currentUser.getUsername());
        chatService.sendMessage(gameId, sender, text);
    }


}