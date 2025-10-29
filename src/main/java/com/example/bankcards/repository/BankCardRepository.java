package com.example.bankcards.repository;

import com.example.bankcards.entity.BankCard;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BankCardRepository extends CrudRepository<BankCard, Long> {
}
