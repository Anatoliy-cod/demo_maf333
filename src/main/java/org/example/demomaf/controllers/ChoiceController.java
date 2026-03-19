package org.example.demomaf.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ChoiceController {
    @GetMapping("/choice")
    public String choice() {
        return "login-choice";
    }
}