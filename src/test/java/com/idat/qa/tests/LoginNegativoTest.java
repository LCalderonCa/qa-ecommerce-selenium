package com.idat.qa.tests;

import com.idat.qa.api.AccountApiClient;
import com.idat.qa.base.BaseTest;
import com.idat.qa.model.User;
import com.idat.qa.pages.LoginPage;
import com.idat.qa.reports.ReportLogger;
import com.idat.qa.utils.TestDataFactory;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * CASOS NEGATIVOS DE INICIO DE SESION.
 * Verifica que el sistema BLOQUEE el acceso y muestre el mensaje de error correcto.
 */
public class LoginNegativoTest extends BaseTest {

    private static final String MSG_CREDENCIALES_INVALIDAS = "Your email or password is incorrect!";
    private static final String USUARIO_EXISTENTE = "{USUARIO_EXISTENTE}";

    private User usuarioExistente;
    private boolean usuarioCreado;

    @BeforeClass(alwaysRun = true)
    public void crearUsuarioExistente() {
        usuarioExistente = TestDataFactory.newUser();
        usuarioCreado = AccountApiClient.createAccount(usuarioExistente);
    }

    @BeforeMethod(alwaysRun = true)
    public void abrirLogin() {
        freshSession();
    }

    @DataProvider(name = "credencialesInvalidas")
    public Object[][] credencialesInvalidas() {
        return new Object[][]{
                {"Contrasena incorrecta de un usuario existente", USUARIO_EXISTENTE, "ClaveIncorrecta999"},
                {"Email no registrado", TestDataFactory.uniqueEmail("no.registrado"), "Cualquiera123"},
                {"Email existente con mayusculas y contrasena incorrecta", USUARIO_EXISTENTE + "_MAYUS", "x"},
                {"Inyeccion SQL en el email", "admin'--@testmail.com", "' OR '1'='1"},
        };
    }

    @Test(groups = {"negativos", "login"}, dataProvider = "credencialesInvalidas",
            description = "Login fallido - credenciales invalidas")
    public void loginConCredencialesInvalidas(String caso, String email, String password) {
        String emailReal = resolverEmail(email);
        ReportLogger.step("Caso: " + caso + " | email: " + emailReal);

        LoginPage login = new LoginPage(driver).open().attemptLogin(emailReal, password);

        assertTrue(login.isLoginErrorDisplayed(), "El sistema no mostro mensaje de error");
        String mensaje = login.getLoginErrorMessage();
        ReportLogger.systemMessage(caso, mensaje);

        assertEquals(mensaje, MSG_CREDENCIALES_INVALIDAS, "Mensaje de error inesperado");
        assertFalse(login.header().isUserLoggedIn(), "El sistema permitio el acceso con credenciales invalidas");
        assertTrue(login.getCurrentUrl().contains("/login"), "El usuario salio de la pagina de login");
        ReportLogger.pass("Acceso bloqueado correctamente");
    }

    @DataProvider(name = "camposInvalidos")
    public Object[][] camposInvalidos() {
        return new Object[][]{
                {"Email vacio", "", "Clave123", "email"},
                {"Contrasena vacia", "usuario@testmail.com", "", "password"},
                {"Formato de email sin @", "usuario.sin.arroba", "Clave123", "email"},
                {"Formato de email incompleto", "usuario@", "Clave123", "email"},
        };
    }

    @Test(groups = {"negativos", "login"}, dataProvider = "camposInvalidos",
            description = "Login fallido - validacion de campos obligatorios y formato")
    public void loginConCamposInvalidos(String caso, String email, String password, String campo) {
        ReportLogger.step("Caso: " + caso);

        LoginPage login = new LoginPage(driver).open().attemptLogin(email, password);

        String mensaje = campo.equals("email")
                ? login.getLoginEmailValidationMessage()
                : login.getLoginPasswordValidationMessage();
        ReportLogger.systemMessage(caso + " (validacion del navegador)", mensaje);

        assertFalse(mensaje.isBlank(), "El navegador no mostro validacion para el campo " + campo);
        assertFalse(login.header().isUserLoggedIn(), "El sistema permitio el acceso");
        assertTrue(login.getCurrentUrl().contains("/login"), "El formulario se envio con datos invalidos");
        ReportLogger.pass("El formulario no se envio: validacion correcta del campo '" + campo + "'");
    }

    private String resolverEmail(String email) {
        if (!email.startsWith(USUARIO_EXISTENTE)) {
            return email;
        }
        if (!usuarioCreado) {
            throw new SkipException("No se pudo crear el usuario de prueba por API; se omite el caso");
        }
        return email.endsWith("_MAYUS") ? usuarioExistente.email().toUpperCase() : usuarioExistente.email();
    }

    @AfterClass(alwaysRun = true)
    public void eliminarUsuarioExistente() {
        if (usuarioCreado) {
            AccountApiClient.deleteAccount(usuarioExistente);
        }
    }
}
