package org.example.demomaf.controllers;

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

    @GetMapping("/gamers")
    public String gamers(Model model) {
        List<Gamer> gamers = gamerService.findAll();
        model.addAttribute("gamers", gamers);
        return "admin_gamers";
    }

    @PostMapping("/gamers/save")
    public String saveGamer(@RequestParam Long id,
                            @RequestParam(required = false) boolean admin) {
        Gamer gamer = gamerService.findById(id);
        gamer.setAdmin(admin);
        gamerService.save(gamer);
        return "redirect:/admin/gamers";
    }

    @PostMapping("/gamers/delete/{id}")
    public String deleteGamer(@PathVariable Long id) {
        gamerService.deleteById(id);
        return "redirect:/admin/gamers";
    }

    @GetMapping("/games")
    public String games(Model model) {
        List<Game> games = gameService.findAllGames();
        model.addAttribute("games", games);
        return "admin_games";
    }

    @PostMapping("/games/finish/{id}")
    public String finishGame(@PathVariable Long id) {
        gameService.finishGame(id);
        return "redirect:/admin/games";
    }
}