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
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * CASOS NEGATIVOS DE CREACION DE USUARIO.
 */
public class RegistroNegativoTest extends BaseTest {

    private static final String MSG_EMAIL_EXISTENTE = "Email Address already exist!";

    private User usuarioExistente;
    private boolean usuarioCreado;

    @BeforeClass(alwaysRun = true)
    public void crearUsuarioExistente() {
        usuarioExistente = TestDataFactory.newUser();
        usuarioCreado = AccountApiClient.createAccount(usuarioExistente);
    }

    @BeforeMethod(alwaysRun = true)
    public void abrirInicio() {
        freshSession();
    }

    @Test(groups = {"negativos", "registro"},
            description = "Registro fallido - email ya registrado")
    public void registroConEmailExistente() {
        if (!usuarioCreado) {
            throw new SkipException("No se pudo crear el usuario de prueba por API; se omite el caso");
        }
        ReportLogger.step("Intentar registrar nuevamente el email: " + usuarioExistente.email());
        LoginPage login = new LoginPage(driver).open().attemptSignup("Otro Usuario", usuarioExistente.email());

        String mensaje = login.getSignupErrorMessage();
        ReportLogger.systemMessage("Email duplicado", mensaje);

        assertEquals(mensaje, MSG_EMAIL_EXISTENTE, "Mensaje de error inesperado");
        assertTrue(login.getCurrentUrl().contains("/signup") || login.getCurrentUrl().contains("/login"),
                "El sistema avanzo al formulario de cuenta con un email duplicado");
        ReportLogger.pass("El sistema impidio registrar un email duplicado");
    }

    @Test(groups = {"negativos", "registro"},
            description = "Registro fallido - nombre vacio")
    public void registroConNombreVacio() {
        LoginPage login = new LoginPage(driver).open().attemptSignup("", TestDataFactory.uniqueEmail("sin.nombre"));

        String mensaje = login.getSignupNameValidationMessage();
        ReportLogger.systemMessage("Nombre vacio (validacion del navegador)", mensaje);

        assertFalse(mensaje.isBlank(), "No se valido el nombre obligatorio");
        assertTrue(login.isLoaded(), "El formulario se envio sin nombre");
        ReportLogger.pass("El formulario de registro no se envio sin nombre");
    }

    @Test(groups = {"negativos", "registro"},
            description = "Registro fallido - email con formato invalido")
    public void registroConEmailInvalido() {
        LoginPage login = new LoginPage(driver).open().attemptSignup("Usuario Prueba", "correo-invalido.com");

        String mensaje = login.getSignupEmailValidationMessage();
        ReportLogger.systemMessage("Email invalido (validacion del navegador)", mensaje);

        assertFalse(mensaje.isBlank(), "No se valido el formato del email");
        assertTrue(login.isLoaded(), "El formulario se envio con un email invalido");
        ReportLogger.pass("El formulario de registro no se envio con email invalido");
    }

    @AfterClass(alwaysRun = true)
    public void eliminarUsuarioExistente() {
        if (usuarioCreado) {
            AccountApiClient.deleteAccount(usuarioExistente);
        }
    }
}
