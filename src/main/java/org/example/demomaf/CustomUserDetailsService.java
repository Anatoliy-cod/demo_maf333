package org.example.demomaf;


import org.example.demomaf.Repositorion.GamerRepository;
import org.example.demomaf.model.Gamer;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import java.util.ArrayList;
import java.util.List;

//по сути этот класс это переходник между спрингом и моем представлении
//о пользователе
public class CustomUserDetailsService implements UserDetailsService {
    //подключаем репозиторий
    private final GamerRepository gamerRepository;

    public CustomUserDetailsService(GamerRepository gamerRepository) {
        this.gamerRepository = gamerRepository;
    }
    //реализуем метод лоад юзер бай юзернейм
    //

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        Gamer gamer = gamerRepository.findByLogin(login);
        if (gamer == null) {
            throw new UsernameNotFoundException("Gamer not found: " + login);
        }

        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        if (gamer.isAdmin()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        }

        return User.builder()
                .username(gamer.getLogin())
                .password(gamer.getPassword())
                .authorities(authorities)
                .build();
    }
}