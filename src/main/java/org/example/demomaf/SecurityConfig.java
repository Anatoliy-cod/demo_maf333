package org.example.demomaf;

import org.example.demomaf.Repositorion.GamerRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
//это конфигурациооный файл в котором мы прописываем условия безопасно работы нашего спринг приложения


//в основном у нас он сущесвтует что бы допускать или не допускать пользователя на определнные енпоинты

@Configuration
@EnableMethodSecurity

public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())//

                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/", "/choice", "/register", "/login", "/logout", "/setup/**", "/css/**", "/js/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")  // тільки для адмінів
                        .anyRequest().authenticated()
                )//это мы описываем на какие енпоинты можно ходить без регистрации. где не нужна регистрация
                .formLogin(form -> form
                        .loginPage("/login")//для авторизации нас будет перенаправлять на страеичку логин
                        .loginProcessingUrl("/doLogin")//данные в форме отправляются на ду логин
                        //какие данные прилетят?
                        .usernameParameter("login")//логин. это название для логина
                        .passwordParameter("password")//пароль. это назваине для пароля
                        .defaultSuccessUrl("/home", true)//если логин успешно произошел перенаправить
                        //пользователя на хоум
                        .permitAll()//логинится разрешить всем
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")//после перехода на ендпоинт лагаут
                        .logoutSuccessUrl("/login?logout")//перейти на страничку логин
                        .permitAll()//можно всем
                );
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(GamerRepository gamerRepository) {
        return new CustomUserDetailsService(gamerRepository);//этот бин возвращает обьект этого класса переходника
    }

    @Bean//я реализую пасворд енкодер
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();//подсовываю ему бкрипт пасворд енкодер дабы он хешировал пароль
        //мой так
    }
}