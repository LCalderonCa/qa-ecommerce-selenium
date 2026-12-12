package com.idat.qa.model;

/**
 * Datos de un usuario de la tienda.
 *
 * @param title        Mr / Mrs
 * @param birthDay     1..31
 * @param birthMonth   1..12 (valor del combo)
 * @param birthYear    ej. 1995
 */
public record User(
        String name,
        String email,
        String password,
        String title,
        String birthDay,
        String birthMonth,
        String birthYear,
        String firstName,
        String lastName,
        String company,
        String address1,
        String address2,
        String country,
        String state,
        String city,
        String zipcode,
        String mobileNumber
) {

    public String fullName() {
        return firstName + " " + lastName;
    }

    /** Devuelve una copia del usuario con otro email. */
    public User withEmail(String newEmail) {
        return new User(name, newEmail, password, title, birthDay, birthMonth, birthYear, firstName, lastName,
                company, address1, address2, country, state, city, zipcode, mobileNumber);
    }

    @Override
    public String toString() {
        return "User{name='" + name + "', email='" + email + "'}"; // no se imprime la contrasena
    }
}
