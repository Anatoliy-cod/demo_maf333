package org.example.demomaf.controllers;

import org.example.demomaf.model.Game;
import org.example.demomaf.services.GameService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    private final GameService gameService;

    public HomeController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping("/home")
    public String home(Model model) {
        List<Game> waitingGames = gameService.getWaitingGames();
        model.addAttribute("games", waitingGames);
        return "home";
    }
}