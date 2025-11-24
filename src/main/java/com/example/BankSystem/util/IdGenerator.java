package com.example.BankSystem.util;


import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Random;

public class IdGenerator {
    private static final Random RANDOM = new Random();
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
            .withLocale(Locale.getDefault()).withZone(ZoneId.of("UTC"));

    public static String generateAccountNumber(String holderName) {
        String initials = holderName.replaceAll("[^A-Za-z]", "").toUpperCase();
        if(initials.length() >= 3) initials = initials.substring(0,3);
        else initials = String.format("%-3s", initials).replace(' ', 'X');
        int digits = 1000 + RANDOM.nextInt(9000);
        return initials + digits;
    }

    public static String generateTransactionId() {
        return "TXN-" + DATE.format(Instant.now()) + "-" + (100 + RANDOM.nextInt(900));
    }
}
