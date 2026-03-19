package org.example.demomaf.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity//эта анотация говорит тчо эта сущность. по ней будет строится наша бд
@Table(name = "games")//сама таблица будет называтся гейм(игры)
public class Game {
    //гейм имеет ид которое устанавливается автоматически и
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)//ид устанавливается уникальным
    private Long id;

    private String name;//название комнаты
    private int maxPlayers;//максимальное количество игроков(на самом деле не максимальное а единственное)
    private String winner;//поле виннер-говорит какая команнда победила
    // єто поле вроде далее реализовівалось для указания кто победил мафия или мирніе

    @Enumerated(EnumType.STRING)//эта анотация говорит хибернейт как сохранять енам в базе.
    //в данном случае хранить как строку а не как число.



    private GameStatus status;//статус игры



    @ManyToOne//связь в табличке мени ту ван. много к 1
    @JoinColumn(name = "creator_id")
    private Gamer creator;//то есть тут мы говорим что много игр пренадлежит 1 создателю

    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL)
    //тут говорится-одна игра связана с многими игроками в игре. это хорошо
    private List<PlayerInGame> players = new ArrayList<>();




    @Enumerated(EnumType.STRING)
    private GamePhase phase = GamePhase.DAY_TALK; // початкова фаза – день.разговор
    //но это поле может мннятся. пока день телк.

    private LocalDateTime phaseEndTime;// время когда фаза закончится

    public Game() {}

    public Game(String name, int maxPlayers, Gamer creator) {
        this.name = name;
        this.maxPlayers = maxPlayers;
        this.creator = creator;
        this.status = GameStatus.WAITING;
  ;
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

    public LocalDateTime getPhaseEndTime() {
        return phaseEndTime;
    }

    public void setPhaseEndTime(LocalDateTime phaseEndTime) {
        this.phaseEndTime = phaseEndTime;
    }

    public String getWinner() {
        return winner;
    }

    public void setWinner(String winner) {
        this.winner = winner;
    }
}