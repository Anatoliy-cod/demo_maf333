package org.example.demomaf.model;

import jakarta.persistence.*;


@Entity
@Table(name = "chat_messages")
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @ManyToOne
    @JoinColumn(name = "sender_id")
    private Gamer sender; // може бути null для системних повідомлень

    private String text;



    // Конструктори
    public ChatMessage() {}

    public ChatMessage(Game game, Gamer sender, String text) {
        this.game = game;
        this.sender = sender;
        this.text = text;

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

    public Gamer getSender() {
        return sender;
    }

    public void setSender(Gamer sender) {
        this.sender = sender;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

}