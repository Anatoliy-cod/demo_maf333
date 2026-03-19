package org.example.demomaf.services;

import org.example.demomaf.Repositorion.GamerRepository;
import org.example.demomaf.model.Gamer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class GamerService {

    private final GamerRepository gamerRepository;

    public GamerService(GamerRepository gamerRepository) {
        this.gamerRepository = gamerRepository;
    }

    @Transactional
    public void addGamer(String login, String encodedPassword) {
        if (gamerRepository.findByLogin(login) != null) {
            throw new RuntimeException("Gamer already exists: " + login);
        }
        Gamer gamer = new Gamer();
        gamer.setLogin(login);
        gamer.setPassword(encodedPassword);
        gamerRepository.save(gamer);
    }

    public Gamer findByLogin(String login) {
        return gamerRepository.findByLogin(login);
    }

    @Transactional
    public void save(Gamer gamer) {
        gamerRepository.save(gamer);
    }

    @Transactional(readOnly = true)
    public List<Gamer> findAll() {
        return gamerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Gamer findById(Long id) {
        Optional<Gamer> opt = gamerRepository.findById(id);
        if (opt.isEmpty()) {
            throw new RuntimeException("Gamer not found");
        }
        return opt.get();
    }

    @Transactional
    public void deleteById(Long id) {
        gamerRepository.deleteById(id);
    }
}