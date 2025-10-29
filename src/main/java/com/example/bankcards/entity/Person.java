package com.example.bankcards.entity;

import com.example.bankcards.entity.Enum.RoleUsers;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "users_tbl")
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPerson;

    @Column(name = "role")
    @ElementCollection(targetClass = RoleUsers.class, fetch = FetchType.EAGER)
    private Set<RoleUsers> role = new HashSet<>();

    @Column(name = "password_user")
    private String password;

    @Column(name = "login_user")
    private String login;

    @Column(name = "name_user")
    private String name;

    @OneToMany(mappedBy = "person", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<UserRecord> userRecords = new ArrayList<>();

    public Person(Set<RoleUsers> role, String password, String login) {
        this.role = role;
        this.password = password;
        this.login = login;
    }

    public Person(Set<RoleUsers> role, String password, String login, String name) {
        this.role = role;
        this.password = password;
        this.login = login;
        this.name = name;
    }

    public List<UserRecord> getUserRecords() {
        return userRecords;
    }

    public void setUserRecords(List<UserRecord> userRecords) {
        this.userRecords = userRecords;
    }

    public Person() {
    }

    public Long getIdPerson() {
        return idPerson;
    }

    public void setIdPerson(Long idPerson) {
        this.idPerson = idPerson;
    }

    public Set<RoleUsers> getRole() {
        return role;
    }

    public void setRole(Set<RoleUsers> role) {
        this.role = role;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<BankCard> getCards(){
        return userRecords.stream().map(UserRecord::getCard).collect(Collectors.toList());
    }

    public void addCard(BankCard card) {
        UserRecord userRecord = new UserRecord(this, card);
        this.userRecords.add(userRecord);
    }
}
