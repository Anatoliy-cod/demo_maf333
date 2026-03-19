package org.example.demomaf.controllers;

import org.example.demomaf.model.Game;
import org.example.demomaf.services.GameService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/game")
public class GameApiController {
    private final GameService gameService;
    public GameApiController(GameService gameService) {
        this.gameService = gameService;
    }
    @GetMapping("/{id}/phase")
    public String getGamePhase(@PathVariable Long id) {
        Game game = gameService.getGameById(id);
        return game.getPhase().toString();
    }
}