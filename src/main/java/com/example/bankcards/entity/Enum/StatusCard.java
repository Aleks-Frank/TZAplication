package com.example.bankcards.entity.Enum;

public enum StatusCard {
    ACTIVE ("Активна"),
    BLOCKED("Заблокировано"),
    DEADLINE ("Истек срок");

    private final String status;

    StatusCard(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
