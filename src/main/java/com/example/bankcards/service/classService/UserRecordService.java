package com.example.bankcards.service.classService;

import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.Person;
import com.example.bankcards.entity.UserRecord;
import com.example.bankcards.repository.UserRecordRepository;
import com.example.bankcards.service.interfaceForService.UserRecordServiceInter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserRecordService implements UserRecordServiceInter {

    private final UserRecordRepository userRecordRepository;

    @Autowired
    public UserRecordService(UserRecordRepository userRecordRepository) {
        this.userRecordRepository = userRecordRepository;
    }

    @Override
    public void createUserRecord(UserRecord userRecord) {
        userRecordRepository.save(userRecord);
    }

    @Override
    public Optional<UserRecord> findById(Long id) {
        return userRecordRepository.findById(id);
    }

    @Override
    public void deleteRecord(Long id) {
        userRecordRepository.deleteById(id);
    }

    public void addCardToUser(Person person, BankCard card) {
        if (!userRecordRepository.existsByPersonIdPersonAndCardNumCard(person.getIdPerson(), card.getNumCard())) {
            UserRecord userRecord = new UserRecord(person, card);
            userRecordRepository.save(userRecord);
        }
    }

    public void removeCardFromUser(Long personId, Long cardId) {
        userRecordRepository.findByPersonIdPersonAndCardNumCard(personId, cardId)
                .ifPresent(userRecordRepository::delete);
    }

    public List<BankCard> getUserCards(Long personId) {
        return userRecordRepository.findByPersonIdPerson(personId).stream()
                .map(UserRecord::getCard)
                .collect(Collectors.toList());
    }

    public List<UserRecord> getUserRecords(Long personId) {
        return userRecordRepository.findByPersonIdPerson(personId);
    }
}
