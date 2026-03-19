package org.example.demomaf.services;

import org.example.demomaf.Repositorion.GamerRepository;
import org.example.demomaf.model.Gamer;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

//сервисы нужны для работы с базой данных. Мы создаем методы для работы с бд
//свои собственные методы.
@Service//указываю что это сервис
public class GamerService {
    //хардкодю сюда репозиторий что бы юзать стандартные методы
    private final GamerRepository gamerRepository;

    public GamerService(GamerRepository gamerRepository) {
        this.gamerRepository = gamerRepository;
    }

    @Transactional
    //создаю метод-добавить геймера
    public void addGamer(String login, String encodedPassword) {//метод принимает логин и пароль
        if (gamerRepository.findByLogin(login) != null) {//если логин пользователя уже есть
            throw new RuntimeException("Gamer already exists: " + login);
        }//выкидываем ошибку что пользователь уже зарегестрирован
        Gamer gamer = new Gamer();
        gamer.setLogin(login);
        gamer.setPassword(encodedPassword);
        gamerRepository.save(gamer);

//выше я создаю новый обьект геймера и устанавливаю логин и хешированый пароль. И сохраняю гецмера в бд

        }
         //просто обертка-найти по логину для репощитория геймера
    public Gamer findByLogin(String login) {
        return gamerRepository.findByLogin(login);
    }
//тоже но для сейв
    @Transactional
    public void save(Gamer gamer) {
        gamerRepository.save(gamer);
    }

//это я так понимаю метод что бы найти всех игроков да? нужен он для админки или где он использовался
    @Transactional(readOnly = true)
    public List<Gamer> findAll() {
        return gamerRepository.findAll();
    }
//метод принимает ид игрока
    //должен вернуть обьетк типа геймер
    @Transactional(readOnly = true)
    //
    public Gamer findById(Long id) {
        //вызываем метод найти игрока по ид и сделать его геймером
        Optional<Gamer> opt = gamerRepository.findById(id);
        // при єтом нам дает опшионал то есть или геймер будет или нал если нал то відать ошибку
        if (opt.isEmpty()) {
            throw new RuntimeException("Gamer not found");
        }
        //если обьект есть достаем его из опшинал
        return opt.get();
    }
//тут ясно. удалить по ид
    @Transactional
    public void deleteById(Long id) {
        gamerRepository.deleteById(id);
    }
}