package com.example.bankcards.entity;

import com.example.bankcards.entity.Enum.StatusCard;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.Random;

@Entity
@Table(name = "bank_card_tbl")
public class BankCard {

    @Id
    @Column(name = "card_id")
    private Long numCard;

    @Column(name = "name_owner")
    @NotEmpty
    private String owner;

    @Column(name = "deadline")
    @NotNull(message = "date is not empty")
    private LocalDate validityPeriod;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    @NotNull
    private StatusCard status;

    @Min(value = 0, message = "value do not < 0")
    @Column(name = "balance")
    private int balance;

    public BankCard() {
    }

    public BankCard(String owner, LocalDate validityPeriod, StatusCard status, int balance) {
        this.numCard = generateNumberCard();
        this.owner = owner;
        this.validityPeriod = validityPeriod;
        this.status = status;
        this.balance = balance;
    }

    public BankCard(String owner, LocalDate validityPeriod, int balance) {
        this.numCard = generateNumberCard();
        this.owner = owner;
        this.validityPeriod = validityPeriod;
        this.status = StatusCard.ACTIVE;
        this.balance = balance;
    }

    public BankCard(Long numCard, String owner, LocalDate validityPeriod, StatusCard status, int balance) {
        this.numCard = numCard;
        this.owner = owner;
        this.validityPeriod = validityPeriod;
        this.status = status;
        this.balance = balance;
    }

    public Long getNumCard() {
        return numCard;
    }

    public void setNumCard(Long numCard) {
        this.numCard = numCard;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public LocalDate getValidityPeriod() {
        return validityPeriod;
    }

    public void setValidityPeriod(LocalDate validityPeriod) {
        this.validityPeriod = validityPeriod;
    }

    public StatusCard getStatus() {
        return status;
    }

    public void setStatus(StatusCard status) {
        this.status = status;
    }

    public int getBalance() {
        return balance;
    }

    public void setBalance(int balance) {
        this.balance = balance;
    }

    private Long generateNumberCard(){
        Random random = new Random();
        char[] parts = new char[16];
        parts[0] = (char) ('1' + random.nextInt(9));
        for (int i = 1; i < parts.length; i++){
            parts[i] = (char) ('0' + random.nextInt(10));
        }
        return Long.parseLong(new String(parts));
    }

    public String getEncryptedCard(){
        String codeCard = numCard.toString().substring(numCard.toString().length() - 4);
        return "**** **** **** " + codeCard;
    }

}
