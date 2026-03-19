package org.example.demomaf.controllers;

import org.example.demomaf.model.Gamer;
import org.example.demomaf.services.GamerService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/setup")
public class AdminInitController {

    private final GamerService gamerService;
    private final PasswordEncoder passwordEncoder;

    public AdminInitController(GamerService gamerService, PasswordEncoder passwordEncoder) {
        this.gamerService = gamerService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/create-admin")
    public String createAdmin() {
        // Перевіряємо, чи вже є admin
        Gamer admin = gamerService.findByLogin("admin");
        if (admin != null) {
            return "Адмін вже існує!";
        }

        // Створюємо нового гравця
        gamerService.addGamer("admin", passwordEncoder.encode("admin"));
        admin = gamerService.findByLogin("admin");
        admin.setAdmin(true);
        gamerService.save(admin);

        return "Адмін успішно створений! Логін: admin, Пароль: admin";
    }
}