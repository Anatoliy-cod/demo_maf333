package org.example.demomaf;

import org.springframework.ui.Model;
import org.example.demomaf.services.GamerService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class GamerController {

    private final GamerService gamerService;
    private final PasswordEncoder passwordEncoder;

    public GamerController(GamerService gamerService, PasswordEncoder passwordEncoder) {
        this.gamerService = gamerService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register")
    public String showRegisterForm() {
        return "register";
    }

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

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }
}