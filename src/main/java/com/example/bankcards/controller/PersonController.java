package com.example.bankcards.controller;

import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.Enum.RoleUsers;
import com.example.bankcards.entity.Person;
import com.example.bankcards.service.classService.UserRecordService;
import com.example.bankcards.service.interfaceForService.CardServiceIntel;
import com.example.bankcards.service.interfaceForService.PersonServiceInter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Set;

@Controller
public class PersonController {

    private final PersonServiceInter personServiceInter;
    private final PasswordEncoder passwordEncoder;
    private final CardServiceIntel cardService;
    private final UserRecordService userRecordService;

    @Autowired
    public PersonController(PersonServiceInter personServiceInter, PasswordEncoder passwordEncoder, CardServiceIntel cardService, UserRecordService userRecordService) {
        this.personServiceInter = personServiceInter;
        this.passwordEncoder = passwordEncoder;
        this.cardService = cardService;
        this.userRecordService = userRecordService;
    }

    @GetMapping("/persons")
    public String showCardsList(@RequestParam(value = "search", required = false) String search, Model model){
        List<Person> persons;

        if (search != null && !search.trim().isEmpty()) {
            persons = personServiceInter.findByNameContainingIgnoreCase(search.trim());
            model.addAttribute("search", search);
        } else {
            persons = personServiceInter.showAll();
        }
        model.addAttribute("persons", persons);
        return "usersList";
    }

    @GetMapping("/person/create")
    public String showCreateForm(Model model){
        model.addAttribute("person", new Person());
        return "personCreate";
    }

    @PostMapping("/person/create")
    public String createPersons(
            @RequestParam("name") String name,
            @RequestParam("login") String login,
            @RequestParam("password") String password)
    {

        Person person = new Person(Collections.singleton(RoleUsers.USER), passwordEncoder.encode(password), login, name);
        personServiceInter.saveUser(person);
        return "redirect:/persons";
    }

    @GetMapping("/person/{userId}/cards")
    public String showUserCards(@PathVariable Long userId, Model model) {
        Person user = personServiceInter.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        model.addAttribute("user", user);
        model.addAttribute("cards", user.getCards());
        return "userCards";
    }

    @GetMapping("/person/{userId}/create-card")
    public String redirectToCreateCard(@PathVariable Long userId) {
        return "redirect:/card/create/" + userId;
    }

    @GetMapping("/person/delete/{id}")
    public String deleteCard(@PathVariable Long id){
        personServiceInter.deleteUser(id);
        return "redirect:/persons";
    }

    @GetMapping("/person/edit/{userId}")
    public String showEditForm(@PathVariable Long userId, Model model) {
        Person user = personServiceInter.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        model.addAttribute("user", user);
        return "personEdit";
    }


    @PostMapping("/person/edit/{userId}")
    public String updateUser(
            @PathVariable Long userId,
            @RequestParam("name") String name,
            @RequestParam("login") String login,
            @RequestParam(value = "password", required = false) String password,
            @RequestParam(value = "roles", required = false) Set<RoleUsers> roles) {

        Person existPerson = new Person(roles, password, login, name);

        try {
            personServiceInter.updateUser(userId, existPerson);
            return "redirect:/persons?success=user_updated";
        } catch (Exception e) {
            return "redirect:/person/edit/" + userId + "?error=" + e.getMessage();
        }
    }

}
