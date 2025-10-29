package com.example.bankcards.controller;

import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.Enum.StatusCard;
import com.example.bankcards.entity.Person;
import com.example.bankcards.service.classService.UserRecordService;
import com.example.bankcards.service.interfaceForService.CardServiceIntel;
import com.example.bankcards.service.interfaceForService.PersonServiceInter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.Optional;

@Controller
public class CardController {

    private final CardServiceIntel cardServiceIntel;
    private final PersonServiceInter personServiceInter;
    private final UserRecordService userRecordService;

    @Autowired
    public CardController(CardServiceIntel cardServiceIntel, PersonServiceInter personServiceInter, UserRecordService userRecordService) {
        this.cardServiceIntel = cardServiceIntel;
        this.personServiceInter = personServiceInter;
        this.userRecordService = userRecordService;
    }

//    @GetMapping("/cards")
//    public String showCardsList(Model model){
//        model.addAttribute("cards", cardServiceIntel.showAllCards());
//        return "cardList";
//    }
//
//    @GetMapping("/card/create")
//    public String showCreateForm(Model model){
//        model.addAttribute("card", new BankCard());
//        return "cardCreate";
//    }
//
//    @PostMapping("/card/create")
//    public String createNewCard(
//            @RequestParam("owner") String owner,
//            @RequestParam("validityPeriod") LocalDate date,
//            @RequestParam("balance") int balance
//            ){
//
//        BankCard card = new BankCard(owner, date, balance);
//        cardServiceIntel.saveCard(card);
//        return "redirect:/cards";
//    }

//    @GetMapping("/card/edit/{id}")
//    public String showEditForm(@PathVariable Long id, Model model){
//        Optional<BankCard> card = cardServiceIntel.findById(id);
//        if(card.isPresent()){
//            model.addAttribute("card", card.get());
//            return "cardEdit";
//        }
//        return "redirect:/cards";
//    }
//
//    @PostMapping("/card/edit")
//    public String editCard(@RequestParam("id") Long id, @ModelAttribute BankCard card){
//        cardServiceIntel.update(id, card);
//        return "redirect:/cards";
//    }

    @GetMapping("/card/delete/{id}")
    public String deleteCard(@PathVariable Long id){
        cardServiceIntel.deleteCard(id);
        return "redirect:/cards";
    }

    @GetMapping("/card/delete/{cardId}/user/{userId}")
    public String deleteUserCard(
            @PathVariable Long cardId,
            @PathVariable Long userId) {

        userRecordService.removeCardFromUser(userId, cardId);

        return "redirect:/person/" + userId + "/cards";
    }

    @GetMapping("/card/create/{userId}")
    public String showCreateFormForUser(@PathVariable Long userId, Model model) {
        Person user = personServiceInter.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        BankCard card = new BankCard();
        card.setOwner(user.getName());

        model.addAttribute("card", card);
        model.addAttribute("userId", userId);
        return "cardCreateForUser";
    }

    @PostMapping("/card/create/{userId}")
    public String createNewCardForUser(
            @PathVariable Long userId,
            @RequestParam("validityPeriod") LocalDate date,
            @RequestParam("balance") int balance) {

        Person user = personServiceInter.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        BankCard card = new BankCard(user.getName(), date, balance);
        BankCard savedCard = cardServiceIntel.saveCard(card);

        user.addCard(savedCard);
        personServiceInter.saveUser(user);

        return "redirect:/person/" + userId + "/cards";
    }

    @GetMapping("/card/edit/{cardId}/user/{userId}")
    public String showEditFormForUser(
            @PathVariable Long cardId,
            @PathVariable Long userId,
            Model model) {

        Optional<BankCard> card = cardServiceIntel.findById(cardId);
        if (card.isPresent()) {
            model.addAttribute("card", card.get());
            model.addAttribute("userId", userId);
            return "cardEditForUser";
        }
        return "redirect:/person/" + userId + "/cards";
    }

    @PostMapping("/card/edit")
    public String editCard(
            @RequestParam("id") Long id,
            @RequestParam("owner") String owner,
            @RequestParam("validityPeriod") LocalDate validityPeriod,
            @RequestParam("balance") int balance,
            @RequestParam("status") StatusCard status,
            @RequestParam(value = "userId", required = false) Long userId) {

        BankCard card = new BankCard(id, owner, validityPeriod, status, balance);
        cardServiceIntel.update(id, card);

        if (userId != null) {
            return "redirect:/person/" + userId + "/cards";
        } else {
            return "redirect:/cards";
        }
    }

    @GetMapping("/my-cards/block/{cardId}")
    public String blockCard(@PathVariable Long cardId, Principal principal) {
        try {
            String login = principal.getName();
            Person currentUser = personServiceInter.findByLogin(login)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            boolean cardBelongsToUser = currentUser.getCards().stream()
                    .anyMatch(card -> card.getNumCard().equals(cardId));

            if (!cardBelongsToUser) {
                return "redirect:/myCards?error=access_denied";
            }

            cardServiceIntel.blockCard(cardId);
            return "redirect:/myCards?success=card_blocked";

        } catch (Exception e) {
            return "redirect:/myCards?error=" + e.getMessage();
        }
    }

}
