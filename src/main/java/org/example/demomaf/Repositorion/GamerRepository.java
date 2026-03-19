package org.example.demomaf.Repositorion;

import org.example.demomaf.model.Gamer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GamerRepository extends JpaRepository<Gamer, Long> {
    //далее создаем интерфейс что наследуется от жпа репозитория что принимает и работает с ентети геймер
    //это нужно для того что бы унаследовать готовые методы что предоставил нам спринг для работы с бд
    Gamer findByLogin(String login);//тут мы еще создаем метод нахождения пользователя по логину
    //и превращения его в обьект геймер.
}