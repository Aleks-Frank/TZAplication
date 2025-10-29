package com.example.bankcards.controller;

import com.example.bankcards.entity.Person;
import com.example.bankcards.service.interfaceForService.PersonServiceInter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class LoginController {

    private final PersonServiceInter personServiceInter;

    @Autowired
    public LoginController(PersonServiceInter personServiceInter) {
        this.personServiceInter = personServiceInter;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model){
        model.addAttribute("person", new Person());
        return "registration";
    }

    @PostMapping("/register")
    public String createNewUser(@ModelAttribute Person person, Model model){
        try
        {
            personServiceInter.saveUser(person);
            return "redirect:/login";
        }
        catch (Exception ex)
        {
            model.addAttribute("message", "User exists");
            return "registration";
        }
    }
}