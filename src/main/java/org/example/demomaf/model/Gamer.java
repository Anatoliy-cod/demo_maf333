package org.example.demomaf.model;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
//для начала мы описываем сущность что будет сохранятся в бд. Какие поля в таблице будут
//и какие у них будут названия
@Entity
public class Gamer {
    @Id
    @GeneratedValue//говорим что первичным ключем будет поле ид значение которого будет генерится само
    private Long id;

    //далее так же описываем поля.
    private String login;


    private String password;




    private boolean admin = false;//первоначально у каждого игрока в табоичке поле где указано тру
    //или фолс. Изначально у всех игроков фолс. Если тру то игрок админ







    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isAdmin() {
        return admin;
    }

    public void setAdmin(boolean admin) {
        this.admin = admin;
    }
}