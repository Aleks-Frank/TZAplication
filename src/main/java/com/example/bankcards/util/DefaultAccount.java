package com.example.bankcards.util;

import com.example.bankcards.entity.Enum.RoleUsers;
import com.example.bankcards.entity.Person;
import com.example.bankcards.repository.PersonRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class DefaultAccount {
    private final PersonRepository personRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public DefaultAccount(PersonRepository personRepository, PasswordEncoder passwordEncoder) {
        this.personRepository = personRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void createDefaultAdmin() {
        if (personRepository.findByLogin("admin").isEmpty()) {
            Person admin = new Person();
            admin.setLogin("admin");
            admin.setPassword(passwordEncoder.encode("admin"));
            admin.setName("Administrator");
            admin.setRole(Set.of(RoleUsers.ADMIN));

            personRepository.save(admin);
            System.out.println("Default admin user created");
        }
    }

    private Collection<GrantedAuthority> mapRoles(Person appUser)
    {
        return appUser.getRole().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" +
                        role.name())).collect(Collectors.toList());
    }
}
