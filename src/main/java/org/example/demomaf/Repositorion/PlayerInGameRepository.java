package org.example.demomaf.Repositorion;

import org.example.demomaf.model.PlayerInGame;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerInGameRepository extends JpaRepository<PlayerInGame, Long> {
}