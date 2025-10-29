package com.example.bankcards.service.interfaceForService;

import com.example.bankcards.entity.Person;

import java.util.List;
import java.util.Optional;

public interface PersonServiceInter {

    void saveUser(Person person);

    List<Person> showAll();

    Optional<Person> findById(Long id);

    Optional<Person> findByLogin(String login);

    void deleteUser(Long id);

    List<Person> findByNameContainingIgnoreCase(String name);

    Person updateUser(Long userId, Person userDetails);
}
