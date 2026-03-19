package org.example.demomaf.Repositorion;

import org.example.demomaf.model.Game;
import org.example.demomaf.model.GameStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GameRepository extends JpaRepository<Game, Long> {
    List<Game> findByStatus(GameStatus status);
}