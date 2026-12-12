package com.idat.qa.tests;

import com.idat.qa.api.AccountApiClient;
import com.idat.qa.base.BaseTest;
import com.idat.qa.model.PaymentCard;
import com.idat.qa.model.User;
import com.idat.qa.pages.CartPage;
import com.idat.qa.pages.LoginPage;
import com.idat.qa.pages.PaymentPage;
import com.idat.qa.pages.ProductsPage;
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
 * CASOS NEGATIVOS DE CARRITO / CHECKOUT.
 */
public class CheckoutNegativoTest extends BaseTest {

    private static final String MSG_CHECKOUT_SIN_LOGIN = "Register / Login account to proceed on checkout.";

    private User usuario;
    private boolean usuarioCreado;

    @BeforeClass(alwaysRun = true)
    public void crearUsuario() {
        usuario = TestDataFactory.newUser();
        usuarioCreado = AccountApiClient.createAccount(usuario);
    }

    @BeforeMethod(alwaysRun = true)
    public void sesionLimpia() {
        freshSession();
    }

    @Test(groups = {"negativos", "checkout"},
            description = "Checkout bloqueado - usuario sin iniciar sesion")
    public void checkoutSinIniciarSesion() {
        ReportLogger.step("Agregar un producto al carrito sin iniciar sesion");
        CartPage cart = new ProductsPage(driver).open().addToCartAndViewCart(1);
        assertEquals(cart.getItemCount(), 1, "El producto no se agrego al carrito");

        ReportLogger.step("Intentar hacer checkout");
        cart.attemptCheckoutWithoutLogin();

        assertTrue(cart.isCheckoutModalDisplayed(), "No se mostro el aviso que exige iniciar sesion");
        String mensaje = cart.getCheckoutModalMessage();
        ReportLogger.systemMessage("Checkout sin sesion", mensaje);

        assertEquals(mensaje, MSG_CHECKOUT_SIN_LOGIN, "Mensaje inesperado");
        assertFalse(cart.getCurrentUrl().contains("/checkout"), "El sistema permitio el checkout sin sesion");

        LoginPage login = cart.goToLoginFromCheckoutModal();
        assertTrue(login.isLoaded(), "El enlace del aviso no lleva a Signup / Login");
        ReportLogger.pass("Checkout bloqueado y redireccion a Signup / Login disponible");
    }

    @Test(groups = {"negativos", "checkout"},
            description = "Pago rechazado - datos de tarjeta incompletos")
    public void pagoConDatosIncompletos() {
        if (!usuarioCreado) {
            throw new SkipException("No se pudo crear el usuario de prueba por API; se omite el caso");
        }
        ReportLogger.step("Iniciar sesion y llegar a la pagina de pago");
        new LoginPage(driver).open().loginAs(usuario.email(), usuario.password());
        PaymentPage payment = new ProductsPage(driver).open()
                .addToCartAndViewCart(1)
                .proceedToCheckout()
                .placeOrder();

        ReportLogger.step("Enviar el pago sin nombre ni numero de tarjeta");
        payment.attemptPay(new PaymentCard("", "", "123", "12", "2030"));

        String mensaje = payment.getNameOnCardValidationMessage();
        ReportLogger.systemMessage("Nombre en tarjeta vacio (validacion del navegador)", mensaje);

        assertFalse(mensaje.isBlank(), "No se valido el campo obligatorio 'Name on Card'");
        assertTrue(payment.isStillOnPaymentPage(), "El sistema confirmo el pago sin datos de tarjeta");
        ReportLogger.pass("El pago no se proceso con datos incompletos");
    }

    @AfterClass(alwaysRun = true)
    public void eliminarUsuario() {
        if (usuarioCreado) {
            AccountApiClient.deleteAccount(usuario);
        }
    }
}
