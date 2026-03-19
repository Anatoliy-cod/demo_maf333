package org.example.demomaf.services;

import org.example.demomaf.dto.ChatMessageDTO;
import org.example.demomaf.model.*;
import org.example.demomaf.Repositorion.ChatMessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final GameService gameService;

    public ChatService(ChatMessageRepository chatMessageRepository, GameService gameService) {
        this.chatMessageRepository = chatMessageRepository;
        this.gameService = gameService;
    }

    @Transactional(readOnly = true)
    public List<ChatMessageDTO> getMessages(Long gameId, Long afterId) {
        List<ChatMessage> messages = chatMessageRepository.findByGameIdAndIdGreaterThanOrderByIdAsc(gameId, afterId);
        List<ChatMessageDTO> result = new ArrayList<>();
        for (ChatMessage msg : messages) {
            result.add(convertToDTO(msg));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<ChatMessageDTO> getLastMessages(Long gameId, int limit) {
        List<ChatMessage> messages = chatMessageRepository.findByGameIdOrderByIdDesc(gameId);
        List<ChatMessageDTO> result = new ArrayList<>();

        // Беремо не більше ніж limit повідомлень
        int count = 0;
        for (ChatMessage msg : messages) {
            if (count >= limit) break;
            result.add(convertToDTO(msg));
            count++;
        }

        // Розвертаємо список, щоб були від найстарішого до найновішого
        Collections.reverse(result);
        return result;
    }

    @Transactional
    public void sendMessage(Long gameId, Gamer sender, String text) {
        Game game = gameService.getGameById(gameId);
        GamePhase phase = game.getPhase();


        PlayerInGame senderPig = null;
        for (PlayerInGame pig : game.getPlayers()) {
            if (pig.getGamer().getId().equals(sender.getId())) {
                senderPig = pig;
                break;
            }
        }
        if (senderPig == null) {
            throw new RuntimeException("Ви не в цій грі");
        }
        if (!senderPig.isAlive()) {
            throw new RuntimeException("Мертві не можуть писати в чат");
        }

        // Перевірка: чи можна писати в цій фазі
        if (phase == GamePhase.DAY_VOTE || phase == GamePhase.NIGHT_ACTION) {
            throw new RuntimeException("У цій фазі не можна писати повідомлення");
        }

        // Якщо нічне обговорення – тільки мафія (або дон) можуть писати
        if (phase == GamePhase.NIGHT_TALK) {
            String role = gameService.getPlayerRole(game, sender);
            if (!"MAFIA".equals(role) && !"DON".equals(role)) {
                throw new RuntimeException("Тільки мафія може писати вночі");
            }
        }

        ChatMessage message = new ChatMessage(game, sender, text);
        chatMessageRepository.save(message);
    }

    @Transactional
    public void sendSystemMessage(Long gameId, String text) {
        Game game = gameService.getGameById(gameId);
        ChatMessage message = new ChatMessage(game, null, text); // sender = null для системних
        chatMessageRepository.save(message);
    }

    private ChatMessageDTO convertToDTO(ChatMessage message) {
        ChatMessageDTO dto = new ChatMessageDTO();
        dto.setId(message.getId());
        dto.setSenderName(message.getSender() != null ? message.getSender().getLogin() : "Система");
        dto.setText(message.getText());

        dto.setSystem(message.getSender() == null);
        return dto;
    }
}