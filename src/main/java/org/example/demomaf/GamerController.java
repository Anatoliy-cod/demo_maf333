package org.example.demomaf;
//
import org.springframework.ui.Model;
import org.example.demomaf.services.GamerService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
//говорим что это контроллер
@Controller
public class GamerController {

    private final GamerService gamerService;//добавляем обьект гейм сервис что мы создали
    private final PasswordEncoder passwordEncoder;//добавляем встроенный обьект пасворд енкодер

    public GamerController(GamerService gamerService, PasswordEncoder passwordEncoder) {
        this.gamerService = gamerService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register")//если приходит гет запрос на енпоинт регистер
    public String showRegisterForm() {
        return "register";//выдать хтмл страничку регистер
    }
    //сюда уделить больше внимания как моделе
    @PostMapping("/register")
    public String register(@RequestParam String login,
                           @RequestParam String password,
                           Model model) {
        if (gamerService.findByLogin(login) != null) {
            model.addAttribute("error", "Користувач з таким логіном вже існує");
            return "register";
        }
        String encoded = passwordEncoder.encode(password);
        gamerService.addGamer(login, encoded);
        return "redirect:/login";
    }

    @GetMapping("/login")//если приходит гет запрос на енпоинт логин
    public String showLoginForm() {
        return "login";//выкинуть страничку логина
    }
}