package com.Evently.main.ctrl;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainCtrl {

    @GetMapping("/")
    public String index() {
        return "welcome";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
