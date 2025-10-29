package com.example.bankcards.service.interfaceForService;

import com.example.bankcards.entity.UserRecord;

import java.util.Optional;

public interface UserRecordServiceInter {

    void createUserRecord(UserRecord userRecord);

    Optional<UserRecord> findById(Long id);

    void deleteRecord(Long id);

}
