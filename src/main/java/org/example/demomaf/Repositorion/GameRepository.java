package org.example.demomaf.repo;

import org.example.demomaf.model.Game;
import org.example.demomaf.model.GameStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GameRepository extends JpaRepository<Game, Long> {//у нас репозиторий работает с сущонсть гейм. возвращает первичный ключ типа лонг
    List<Game> findByStatus(GameStatus status);//поверне лист игор по певному статусу

}