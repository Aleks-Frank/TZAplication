package com.example.bankcards.controller;

import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.Person;
import com.example.bankcards.service.interfaceForService.CardServiceIntel;
import com.example.bankcards.service.interfaceForService.PersonServiceInter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.List;

@Controller
public class LocalPersonController {
    private final PersonServiceInter personServiceInter;
    private final CardServiceIntel cardServiceIntel;

    @Autowired
    public LocalPersonController(PersonServiceInter personServiceInter, CardServiceIntel cardServiceIntel) {
        this.personServiceInter = personServiceInter;
        this.cardServiceIntel = cardServiceIntel;
    }

    @GetMapping("/myCards")
    public String showMyCards(Model model, Principal principal) {
        String login = principal.getName();
        Person currentUser = personServiceInter. findByLogin(login)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<BankCard> userCards = currentUser.getCards();

        model.addAttribute("user", currentUser);
        model.addAttribute("cards", userCards);
        return "myCards";
    }
}
