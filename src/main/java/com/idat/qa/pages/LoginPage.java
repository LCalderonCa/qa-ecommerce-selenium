package com.idat.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Pagina "Signup / Login": https://automationexercise.com/login
 * Contiene dos formularios: inicio de sesion y registro (signup).
 */
public class LoginPage extends BasePage {

    // ---- Formulario de inicio de sesion
    private static final By LOGIN_FORM_TITLE = By.xpath("//div[@class='login-form']/h2");
    private static final By LOGIN_EMAIL = By.cssSelector("input[data-qa='login-email']");
    private static final By LOGIN_PASSWORD = By.cssSelector("input[data-qa='login-password']");
    private static final By LOGIN_BUTTON = By.cssSelector("button[data-qa='login-button']");
    private static final By LOGIN_ERROR = By.xpath("//form[@action='/login']/p");

    // ---- Formulario de registro
    private static final By SIGNUP_FORM_TITLE = By.xpath("//div[@class='signup-form']/h2");
    private static final By SIGNUP_NAME = By.cssSelector("input[data-qa='signup-name']");
    private static final By SIGNUP_EMAIL = By.cssSelector("input[data-qa='signup-email']");
    private static final By SIGNUP_BUTTON = By.cssSelector("button[data-qa='signup-button']");
    private static final By SIGNUP_ERROR = By.xpath("//form[@action='/signup']/p");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        navigateTo("/login");
        return waitUntilLoaded();
    }

    public LoginPage waitUntilLoaded() {
        waitVisible(LOGIN_EMAIL);
        waitVisible(SIGNUP_NAME);
        return this;
    }

    public boolean isLoaded() {
        return isVisible(LOGIN_FORM_TITLE, 5) && isVisible(SIGNUP_FORM_TITLE, 5);
    }

    public String getLoginFormTitle() {
        return getText(LOGIN_FORM_TITLE);
    }

    // ------------------------------------------------------------------ login

    private void fillLogin(String email, String password) {
        type(LOGIN_EMAIL, email);
        type(LOGIN_PASSWORD, password);
        click(LOGIN_BUTTON);
    }

    /** Login con credenciales validas: se espera llegar al Home con la sesion iniciada. */
    public HomePage loginAs(String email, String password) {
        fillLogin(email, password);
        handleAdRedirect();
        return new HomePage(driver).waitUntilLoaded();
    }

    /** Intento de login que se espera que FALLE: permanece en esta pagina. */
    public LoginPage attemptLogin(String email, String password) {
        fillLogin(email, password);
        return this;
    }

    public boolean isLoginErrorDisplayed() {
        return isVisible(LOGIN_ERROR, 5);
    }

    public String getLoginErrorMessage() {
        return getText(LOGIN_ERROR);
    }

    public String getLoginEmailValidationMessage() {
        return getValidationMessage(LOGIN_EMAIL);
    }

    public String getLoginPasswordValidationMessage() {
        return getValidationMessage(LOGIN_PASSWORD);
    }

    // ------------------------------------------------------------------ registro

    private void fillSignup(String name, String email) {
        type(SIGNUP_NAME, name);
        type(SIGNUP_EMAIL, email);
        click(SIGNUP_BUTTON);
    }

    /** Primer paso del registro (nombre + email) con datos validos. */
    public AccountInformationPage startSignup(String name, String email) {
        fillSignup(name, email);
        return new AccountInformationPage(driver).waitUntilLoaded();
    }

    /** Intento de registro que se espera que FALLE. */
    public LoginPage attemptSignup(String name, String email) {
        fillSignup(name, email);
        return this;
    }

    public String getSignupErrorMessage() {
        return getText(SIGNUP_ERROR);
    }

    public String getSignupNameValidationMessage() {
        return getValidationMessage(SIGNUP_NAME);
    }

    public String getSignupEmailValidationMessage() {
        return getValidationMessage(SIGNUP_EMAIL);
    }
}
