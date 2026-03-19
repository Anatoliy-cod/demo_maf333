package org.example.demomaf.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "games")
public class Game {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private int maxPlayers;
    private String winner;

    @Enumerated(EnumType.STRING)
    private GameStatus status;

    @ManyToOne
    @JoinColumn(name = "creator_id")
    private Gamer creator;

    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL)
    private List<PlayerInGame> players = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private GamePhase phase = GamePhase.DAY_TALK;

    public Game() {}

    public Game(String name, int maxPlayers, Gamer creator) {
        this.name = name;
        this.maxPlayers = maxPlayers;
        this.creator = creator;
        this.status = GameStatus.WAITING;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public GameStatus getStatus() {
        return status;
    }

    public void setStatus(GameStatus status) {
        this.status = status;
    }

    public Gamer getCreator() {
        return creator;
    }

    public void setCreator(Gamer creator) {
        this.creator = creator;
    }

    public List<PlayerInGame> getPlayers() {
        return players;
    }

    public void setPlayers(List<PlayerInGame> players) {
        this.players = players;
    }

    public GamePhase getPhase() {
        return phase;
    }

    public void setPhase(GamePhase phase) {
        this.phase = phase;
    }

    public String getWinner() {
        return winner;
    }

    public void setWinner(String winner) {
        this.winner = winner;
    }
}