package com.cinemabooking.cinemabookingsystem;

public class PaymentManager {
    public static boolean processPayment(String cardNumber, double amount) {
        // Mock check: confirms if card meets mock minimum 12 digit requirement
        return cardNumber != null && cardNumber.trim().length() >= 12;
    }
}