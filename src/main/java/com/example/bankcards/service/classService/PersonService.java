package com.example.bankcards.service.classService;

import com.example.bankcards.entity.Person;
import com.example.bankcards.repository.PersonRepository;
import com.example.bankcards.security.PersonDetails;
import com.example.bankcards.service.interfaceForService.PersonServiceInter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PersonService implements PersonServiceInter, UserDetailsService {

    private final PasswordEncoder passwordEncoder;

    private final PersonRepository personRepository;

    @Autowired
    public PersonService(PasswordEncoder passwordEncoder, PersonRepository personRepository) {
        this.passwordEncoder = passwordEncoder;
        this.personRepository = personRepository;
    }

    @Override
    public void saveUser(Person person) {
        personRepository.save(person);
    }

    @Override
    public List<Person> showAll() {
        return (List<Person>) personRepository.findAll();
    }

    @Override
    public Optional<Person> findById(Long id) {
        return personRepository.findById(id);
    }

    @Override
    public Optional<Person> findByLogin(String login) {
        return personRepository.findByLogin(login);
    }

    @Override
    public void deleteUser(Long id) {
        personRepository.deleteById(id);
    }

    @Override
    public List<Person> findByNameContainingIgnoreCase(String name) {
        return personRepository.findByNameContainingIgnoreCase(name);
    }

    @Override
    public Person updateUser(Long userId, Person userDetails) {
        Person existingUser = personRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!existingUser.getLogin().equals(userDetails.getLogin())) {
            Optional<Person> userWithSameLogin = personRepository.findByLogin(userDetails.getLogin());
            if (userWithSameLogin.isPresent() && !userWithSameLogin.get().getIdPerson().equals(userId)) {
                throw new RuntimeException("Логин уже занят другим пользователем");
            }
        }

        existingUser.setName(userDetails.getName());
        existingUser.setLogin(userDetails.getLogin());

        if (userDetails.getPassword() != null && !userDetails.getPassword().trim().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(userDetails.getPassword()));
        }

        return personRepository.save(existingUser);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<Person> person = personRepository.findByLogin(username);

        if(person.isEmpty()){
            throw new UsernameNotFoundException("User not found");
        }

        return new PersonDetails(person.get());
    }
}
