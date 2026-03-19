package org.example.demomaf.Repositorion;

import org.example.demomaf.model.GameAction;
import org.example.demomaf.model.PlayerInGame;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GameActionRepository extends JpaRepository<GameAction, Long> {
    List<GameAction> findByGameIdAndActionType(Long gameId, String actionType);
    List<GameAction> findByGameIdAndActionTypeAndActor(Long gameId, String actionType, PlayerInGame actor);
}