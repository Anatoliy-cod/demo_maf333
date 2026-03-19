package org.example.demomaf.model;

import jakarta.persistence.*;

@Entity
@Table(name = "players_in_game")
public class PlayerInGame {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "gamer_id", nullable = false)
    private Gamer gamer;  //говорим что в табоице есть оле геймер ид
    //которое будет получать первичный ключ из таблицы геймер

    @ManyToOne
    @JoinColumn(name = "game_id", nullable = false)
    private Game game; //тоже но из таблицы гейм

    private boolean isAlive = true; //так же есть поле жив игрок или нет. по умолчанию жив
    private String role;//и роль

    public PlayerInGame() {}

    public PlayerInGame(Gamer gamer, Game game) {
        this.gamer = gamer;
        this.game = game;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Gamer getGamer() {
        return gamer;
    }

    public void setGamer(Gamer gamer) {
        this.gamer = gamer;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public boolean isAlive() {
        return isAlive;
    }

    public void setAlive(boolean alive) {
        isAlive = alive;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}