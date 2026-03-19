package org.example.demomaf.Repositorion;

import org.example.demomaf.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findByGameIdAndIdGreaterThanOrderByIdAsc(Long gameId, Long afterId);
    List<ChatMessage> findByGameIdOrderByIdDesc(Long gameId);
}