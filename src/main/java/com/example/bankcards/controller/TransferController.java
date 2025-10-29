package com.example.bankcards.controller;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.Enum.StatusCard;
import com.example.bankcards.entity.Person;
import com.example.bankcards.service.interfaceForService.CardServiceIntel;
import com.example.bankcards.service.interfaceForService.PersonServiceInter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class TransferController {
    private final CardServiceIntel cardService;
    private final PersonServiceInter personService;

    @Autowired
    public TransferController(CardServiceIntel cardService, PersonServiceInter personService) {
        this.cardService = cardService;
        this.personService = personService;
    }

    // Страница перевода между картами
    @GetMapping("/transfer")
    public String showTransferForm(Model model, Principal principal) {
        String login = principal.getName();
        Person currentUser = personService.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<BankCard> userCards = currentUser.getCards().stream()
                .filter(card -> card.getStatus() == StatusCard.ACTIVE)
                .collect(Collectors.toList());

        model.addAttribute("user", currentUser);
        model.addAttribute("userCards", userCards);
        model.addAttribute("transferRequest", new TransferRequest());

        return "transfer";
    }

    // Обработка перевода
    @PostMapping("/transfer")
    public String processTransfer(
            @ModelAttribute TransferRequest transferRequest,
            Principal principal,
            Model model) {

        try {
            String login = principal.getName();
            Person currentUser = personService.findByLogin(login)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Проверяем, что обе карты принадлежат пользователю
            boolean fromCardBelongsToUser = currentUser.getCards().stream()
                    .anyMatch(card -> card.getNumCard().equals(transferRequest.getFromCardId()));

            boolean toCardBelongsToUser = currentUser.getCards().stream()
                    .anyMatch(card -> card.getNumCard().equals(transferRequest.getToCardId()));

            if (!fromCardBelongsToUser || !toCardBelongsToUser) {
                model.addAttribute("error", "Одна из карт не принадлежит вам");
                return showTransferForm(model, principal);
            }

            // Выполняем перевод
            cardService.transferBetweenCards(
                    transferRequest.getFromCardId(),
                    transferRequest.getToCardId(),
                    transferRequest.getAmount()
            );

            model.addAttribute("success", "Перевод успешно выполнен");

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }

        return showTransferForm(model, principal);
    }
}
