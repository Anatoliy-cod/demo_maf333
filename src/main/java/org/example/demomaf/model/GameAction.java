package org.example.demomaf.model;

import jakarta.persistence.*;


@Entity
@Table(name = "game_actions")
public class GameAction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @ManyToOne
    @JoinColumn(name = "actor_id")
    private PlayerInGame actor; // хто виконує дію (може бути null для системних)

    @ManyToOne
    @JoinColumn(name = "target_id")
    private PlayerInGame target; // на кого спрямована дія (може бути null)

    private String actionType; // "VOTE", "KILL", "CHECK", "HEAL"





    // Додаткове поле для результату перевірки (для шерифа)
    private String result; // наприклад, "MAFIA" або "NOT_MAFIA"

    public GameAction() {
    }

    public GameAction(Game game, PlayerInGame actor, PlayerInGame target, String actionType) {
        this.game = game;
        this.actor = actor;
        this.target = target;
        this.actionType = actionType;

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public PlayerInGame getActor() {
        return actor;
    }

    public void setActor(PlayerInGame actor) {
        this.actor = actor;
    }

    public PlayerInGame getTarget() {
        return target;
    }

    public void setTarget(PlayerInGame target) {
        this.target = target;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }


    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }
}