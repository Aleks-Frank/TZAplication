package com.example.bankcards.security;

import com.example.bankcards.service.classService.PersonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AuthProviderImpl implements AuthenticationProvider {

    private final PersonService personService;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthProviderImpl(PersonService personService, PasswordEncoder passwordEncoder) {
        this.personService = personService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String login = authentication.getPrincipal().toString();
        String password = authentication.getCredentials().toString();

        try {
            UserDetails userDetails = personService.loadUserByUsername(login);

            if (passwordEncoder.matches(password, userDetails.getPassword())) {
                System.out.println("Authentication SUCCESSFUL for: " + login);
                System.out.println("User authorities: " + userDetails.getAuthorities());

                return new UsernamePasswordAuthenticationToken(
                        userDetails,
                        userDetails.getPassword(),
                        userDetails.getAuthorities()
                );
            } else {
                System.out.println("Authentication FAILED: Invalid password for: " + login);
                throw new BadCredentialsException("Invalid password");
            }
        } catch (Exception e) {
            System.out.println("Authentication FAILED: " + e.getMessage());
            throw new BadCredentialsException("Authentication failed", e);
        }

    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }

    private User callMyAuthRest(String login, String password){
        try {
            UserDetails person = personService.loadUserByUsername(login);
            if (person != null || person.getPassword().equals(password)) {
                return new User(person.getUsername(), person.getPassword(), person.getAuthorities());
            } else {
                return null;
            }
        } catch (UsernameNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}
