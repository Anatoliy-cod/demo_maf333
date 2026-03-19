package org.example.demomaf.controllers;

import jakarta.transaction.Transactional;
import org.example.demomaf.model.Game;
import org.example.demomaf.model.Gamer;
import org.example.demomaf.services.GameService;
import org.example.demomaf.services.GamerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final GamerService gamerService;
    private final GameService gameService;

    public AdminController(GamerService gamerService, GameService gameService) {
        this.gamerService = gamerService;
        this.gameService = gameService;
    }

    // Список гравців
    @GetMapping("/gamers")
    public String gamers(Model model) {
        List<Gamer> gamers = gamerService.findAll();  // треба додати метод у сервіс
        model.addAttribute("gamers", gamers);
        return "admin_gamers";
    }

    // Збереження гравця (оновлення прав)
    @PostMapping("/gamers/save")
    public String saveGamer(@RequestParam Long id,
                            @RequestParam(required = false) boolean admin) {
        Gamer gamer = gamerService.findById(id);  // треба додати метод
        gamer.setAdmin(admin);
        gamerService.save(gamer);
        return "redirect:/admin/gamers";
    }

    // Видалення гравця
    @PostMapping("/gamers/delete/{id}")
    public String deleteGamer(@PathVariable Long id) {
        gamerService.deleteById(id);  // треба додати метод
        return "redirect:/admin/gamers";
    }

    // Список ігор
    @GetMapping("/games")
    public String games(Model model) {
        List<Game> games = gameService.findAllGames();  // треба додати метод
        model.addAttribute("games", games);
        return "admin_games";
    }

    @PostMapping("/games/finish/{id}")
    public String finishGame(@PathVariable Long id) {
        gameService.finishGame(id);
        return "redirect:/admin/games";
    }
}