package org.example.demomaf.Repositorion;

import org.example.demomaf.model.Gamer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GamerRepository extends JpaRepository<Gamer, Long> {
    Gamer findByLogin(String login);
}