package com.example.bankcards.repository;

import com.example.bankcards.entity.Person;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PersonRepository extends CrudRepository<Person, Long> {
    Optional<Person> findByLogin(String login);
    List<Person> findByNameContainingIgnoreCase(String name);
}
