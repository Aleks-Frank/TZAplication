package com.example.bankcards.service.interfaceForService;

import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.Person;

import java.util.List;
import java.util.Optional;

public interface CardServiceIntel {

    BankCard saveCard(BankCard bankCard);

    BankCard update(Long id, BankCard bankCard);

    Optional<BankCard> findById(Long id);

    List<BankCard> showAllCards();

    List<BankCard> findCardsByIds(List<Long> cardsIds);

    void deleteCard(Long id);

    BankCard createCardForUser(BankCard bankCard, Person person);

    List<BankCard> findCardsByPersonId(Long personId);

    void transferBetweenCards(Long fromCardId, Long toCardId, int amount);

    void blockCard(Long cardId);

}
