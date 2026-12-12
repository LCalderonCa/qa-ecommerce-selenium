package com.idat.qa.utils;

import com.idat.qa.model.PaymentCard;
import com.idat.qa.model.User;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Genera datos de prueba. Cada usuario tiene un email UNICO para que el registro
 * no falle al volver a ejecutar las pruebas (el sitio no permite emails repetidos).
 */
public final class TestDataFactory {

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
    private static final String EMAIL_DOMAIN = "@testmail.com";

    private TestDataFactory() {
    }

    public static String uniqueEmail(String prefix) {
        int random = ThreadLocalRandom.current().nextInt(1000, 9999);
        return prefix + "." + LocalDateTime.now().format(STAMP) + random + EMAIL_DOMAIN;
    }

    public static User newUser() {
        return new User(
                "QA Tester IDAT",
                uniqueEmail("qa.tester"),
                "Idat2026*Qa",
                "Mr",
                "15",
                "6",
                "1998",
                "Juan",
                "Perez",
                "IDAT QA Team",
                "Av. Las Gardenias 123",
                "Oficina 401",
                "Canada",
                "Ontario",
                "Toronto",
                "M5V2T6",
                "987654321"
        );
    }

    public static PaymentCard validCard(User user) {
        return new PaymentCard(user.fullName(), "4111111111111111", "123", "12", "2030");
    }
}
