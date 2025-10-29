package com.example.bankcards.repository;

import com.example.bankcards.entity.UserRecord;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRecordRepository extends CrudRepository<UserRecord, Long> {
    List<UserRecord> findByPersonIdPerson(Long idPerson);

    List<UserRecord> findByCardNumCard(Long numCard);

    Optional<UserRecord> findByPersonIdPersonAndCardNumCard(Long personId, Long cardNum);

    boolean existsByPersonIdPersonAndCardNumCard(Long personId, Long cardNum);
}
