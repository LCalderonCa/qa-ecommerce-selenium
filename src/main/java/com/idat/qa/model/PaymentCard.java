package com.idat.qa.model;

/**
 * Datos de la tarjeta usada en el checkout (datos ficticios de prueba).
 */
public record PaymentCard(
        String nameOnCard,
        String cardNumber,
        String cvc,
        String expiryMonth,
        String expiryYear
) {
}
