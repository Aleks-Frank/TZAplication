package com.example.bankcards.service.classService;

import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.Enum.StatusCard;
import com.example.bankcards.entity.Person;
import com.example.bankcards.repository.BankCardRepository;
import com.example.bankcards.service.interfaceForService.CardServiceIntel;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CardService implements CardServiceIntel {

    private final BankCardRepository cardRepository;
    private final UserRecordService userRecordService;

    @Autowired
    public CardService(BankCardRepository cardRepository, UserRecordService userRecordService) {
        this.cardRepository = cardRepository;
        this.userRecordService = userRecordService;
    }

    @Override
    public BankCard saveCard(BankCard bankCard) {
        cardRepository.save(bankCard);
        return bankCard;
    }

    @Override
    public BankCard update(Long id, BankCard bankCard) {
        BankCard existingCard = cardRepository.findById(id)
                .orElseThrow();

        existingCard.setOwner(bankCard.getOwner());
        existingCard.setValidityPeriod(bankCard.getValidityPeriod());
        existingCard.setStatus(bankCard.getStatus());
        existingCard.setBalance(bankCard.getBalance());

        return cardRepository.save(existingCard);
    }

    @Override
    public BankCard createCardForUser(BankCard bankCard, Person person) {
        BankCard savedCard = cardRepository.save(bankCard);
        userRecordService.addCardToUser(person, savedCard);
        return savedCard;
    }

    @Override
    public List<BankCard> findCardsByPersonId(Long personId) {
        return userRecordService.getUserCards(personId);
    }

    @Override
    public Optional<BankCard> findById(Long id) {
        return cardRepository.findById(id);
    }

    @Override
    public List<BankCard> showAllCards() {
        return (List<BankCard>) cardRepository.findAll();
    }

    @Override
    public List<BankCard> findCardsByIds(List<Long> cardsIds) {
        return (List<BankCard>) cardRepository.findAllById(cardsIds);
    }

    @Override
    public void deleteCard(Long id) {
        cardRepository.deleteById(id);
    }

    @Transactional
    public void transferBetweenCards(Long fromCardId, Long toCardId, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма перевода должна быть положительной");
        }

        BankCard fromCard = cardRepository.findById(fromCardId)
                .orElseThrow(() -> new RuntimeException("Карта отправителя не найдена"));

        BankCard toCard = cardRepository.findById(toCardId)
                .orElseThrow(() -> new RuntimeException("Карта получателя не найдена"));

        if (fromCard.getNumCard().equals(toCard.getNumCard())) {
            throw new IllegalArgumentException("Нельзя переводить на ту же карту");
        }

        if (fromCard.getBalance() < amount) {
            throw new IllegalArgumentException("Недостаточно средств на карте отправителя");
        }

        if (fromCard.getStatus() != StatusCard.ACTIVE) {
            throw new IllegalArgumentException("Карта отправителя не активна");
        }

        if (toCard.getStatus() != StatusCard.ACTIVE) {
            throw new IllegalArgumentException("Карта получателя не активна");
        }

        fromCard.setBalance(fromCard.getBalance() - amount);
        toCard.setBalance(toCard.getBalance() + amount);

        cardRepository.save(fromCard);
        cardRepository.save(toCard);
    }

    @Transactional
    public void blockCard(Long cardId) {
        BankCard card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Карта не найдена"));

        if (card.getStatus() == StatusCard.BLOCKED) {
            throw new IllegalArgumentException("Карта уже заблокирована");
        }

        card.setStatus(StatusCard.BLOCKED);
        cardRepository.save(card);
    }

}
