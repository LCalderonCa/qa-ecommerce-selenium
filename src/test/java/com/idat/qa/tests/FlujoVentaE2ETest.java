package com.idat.qa.tests;

import com.idat.qa.api.AccountApiClient;
import com.idat.qa.base.BaseTest;
import com.idat.qa.model.PaymentCard;
import com.idat.qa.model.User;
import com.idat.qa.pages.AccountCreatedPage;
import com.idat.qa.pages.AccountDeletedPage;
import com.idat.qa.pages.AccountInformationPage;
import com.idat.qa.pages.CartPage;
import com.idat.qa.pages.CheckoutPage;
import com.idat.qa.pages.HomePage;
import com.idat.qa.pages.LoginPage;
import com.idat.qa.pages.OrderPlacedPage;
import com.idat.qa.pages.PaymentPage;
import com.idat.qa.pages.ProductsPage;
import com.idat.qa.reports.ReportLogger;
import com.idat.qa.utils.TestDataFactory;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * FLUJO DE VENTA COMPLETO (camino feliz):
 * 1. Creacion de usuario -> 2. Inicio de sesion -> 3. Carrito -> 4. Checkout
 * <p>
 * Cada etapa es un @Test independiente en el reporte; las etapas dependen de la anterior
 * (dependsOnMethods), por lo que si una falla las siguientes se marcan como omitidas.
 */
public class FlujoVentaE2ETest extends BaseTest {

    private static final int PRODUCTO_1 = 1; // Blue Top
    private static final int PRODUCTO_2 = 2; // Men Tshirt

    private final User user = TestDataFactory.newUser();
    private String nombreProducto1;
    private String nombreProducto2;
    private boolean cuentaEliminada = false;

    @Test(groups = {"e2e", "smoke"},
            description = "Etapa 1 - Creacion de usuario")
    public void crearUsuario() {
        ReportLogger.step("Abrir la pagina de inicio");
        HomePage home = new HomePage(driver).open();
        assertTrue(home.isLoaded(), "La pagina de inicio no cargo correctamente");

        ReportLogger.step("Ir a 'Signup / Login'");
        LoginPage login = home.header().goToSignupLogin();

        ReportLogger.step("Registrar nombre y email unico: " + user.email());
        AccountInformationPage info = login.startSignup(user.name(), user.email());
        assertEquals(info.getPrefilledName(), user.name(), "El nombre no se trasladó al formulario de cuenta");
        assertEquals(info.getPrefilledEmail(), user.email(), "El email no se trasladó al formulario de cuenta");
        ReportLogger.pass("El formulario 'Enter Account Information' muestra el nombre y email ingresados");

        ReportLogger.step("Completar datos de la cuenta y direccion");
        info.fillAccountInformation(user);
        ReportLogger.screenshot("Formulario de registro completado");

        AccountCreatedPage created = info.submit();
        assertEquals(created.getTitle().toUpperCase(), "ACCOUNT CREATED!", "No se mostro la confirmacion de cuenta creada");
        ReportLogger.pass("Cuenta creada: " + created.getTitle());

        HomePage homeLogueado = created.clickContinue();
        assertEquals(homeLogueado.header().getLoggedInUsername(), user.name(),
                "Tras el registro no se muestra 'Logged in as' con el usuario creado");
        ReportLogger.pass("Sesion iniciada automaticamente como: " + user.name());

        ReportLogger.step("Cerrar sesion para validar el login en la siguiente etapa");
        LoginPage loginPage = homeLogueado.header().logout();
        assertTrue(loginPage.isLoaded(), "No se redirigio a la pagina de login tras cerrar sesion");
    }

    @Test(groups = {"e2e", "smoke"}, dependsOnMethods = "crearUsuario",
            description = "Etapa 2 - Inicio de sesion")
    public void iniciarSesion() {
        LoginPage login = new LoginPage(driver).open();
        assertEquals(login.getLoginFormTitle(), "Login to your account");

        ReportLogger.step("Iniciar sesion con el usuario creado: " + user.email());
        HomePage home = login.loginAs(user.email(), user.password());

        assertTrue(home.header().isUserLoggedIn(), "No se inicio sesion");
        assertEquals(home.header().getLoggedInUsername(), user.name(), "El usuario logueado no es el esperado");
        ReportLogger.pass("Login exitoso. Cabecera: 'Logged in as " + user.name() + "'");
    }

    @Test(groups = {"e2e"}, dependsOnMethods = "iniciarSesion",
            description = "Etapa 3 - Adicion de productos al carrito")
    public void agregarProductosAlCarrito() {
        ReportLogger.step("Ir a la pagina de productos");
        ProductsPage products = new HomePage(driver).header().goToProducts();
        nombreProducto1 = products.getProductName(PRODUCTO_1);
        nombreProducto2 = products.getProductName(PRODUCTO_2);

        ReportLogger.step("Agregar '" + nombreProducto1 + "' (" + products.getProductPrice(PRODUCTO_1) + ")");
        products.addToCartAndContinue(PRODUCTO_1);

        ReportLogger.step("Agregar '" + nombreProducto2 + "' (" + products.getProductPrice(PRODUCTO_2) + ") y ver el carrito");
        CartPage cart = products.addToCartAndViewCart(PRODUCTO_2);

        assertEquals(cart.getItemCount(), 2, "El carrito no tiene 2 productos");
        assertEquals(cart.getProductNames(), List.of(nombreProducto1, nombreProducto2), "Productos del carrito incorrectos");
        assertEquals(cart.getQuantity(PRODUCTO_1), "1", "Cantidad incorrecta del producto 1");
        assertEquals(cart.getQuantity(PRODUCTO_2), "1", "Cantidad incorrecta del producto 2");
        assertEquals(cart.getLineTotal(PRODUCTO_1), cart.getUnitPrice(PRODUCTO_1), "Total de linea incorrecto (producto 1)");
        ReportLogger.pass("Carrito con " + cart.getItemCount() + " productos: " + cart.getProductNames());
    }

    @Test(groups = {"e2e"}, dependsOnMethods = "agregarProductosAlCarrito",
            description = "Etapa 4 - Proceso de checkout y pago")
    public void realizarCheckout() {
        CartPage cart = new CartPage(driver).open();

        ReportLogger.step("Proceder al checkout");
        CheckoutPage checkout = cart.proceedToCheckout();

        String direccion = checkout.getDeliveryAddress();
        assertTrue(direccion.contains(user.firstName() + " " + user.lastName()), "La direccion de entrega no muestra el nombre");
        assertTrue(direccion.contains(user.address1()), "La direccion de entrega no muestra la direccion");
        assertTrue(direccion.contains(user.city()), "La direccion de entrega no muestra la ciudad");
        assertTrue(direccion.contains(user.country()), "La direccion de entrega no muestra el pais");
        ReportLogger.pass("Direccion de entrega correcta");

        assertEquals(checkout.getProductNames(), List.of(nombreProducto1, nombreProducto2),
                "Los productos del resumen no coinciden con el carrito");
        ReportLogger.pass("Resumen del pedido correcto. Total: " + checkout.getTotalAmount());

        ReportLogger.step("Agregar comentario y realizar el pedido");
        PaymentPage payment = checkout.addComment("Pedido generado por pruebas automatizadas - QA IDAT").placeOrder();

        PaymentCard card = TestDataFactory.validCard(user);
        ReportLogger.step("Pagar con tarjeta de prueba terminada en " + card.cardNumber().substring(12));
        OrderPlacedPage order = payment.payAndConfirm(card);

        assertEquals(order.getTitle().toUpperCase(), "ORDER PLACED!", "No se confirmo el pedido");
        assertEquals(order.getConfirmationMessage(), "Congratulations! Your order has been confirmed!");
        assertTrue(order.isInvoiceAvailable(), "No se muestra la opcion de descargar la factura");
        ReportLogger.pass("Pedido confirmado: " + order.getConfirmationMessage());
    }

    @Test(groups = {"e2e"}, dependsOnMethods = "realizarCheckout",
            description = "Limpieza - Eliminacion de la cuenta de prueba")
    public void eliminarCuentaDePrueba() {
        AccountDeletedPage deleted = new HomePage(driver).open().header().deleteAccount();
        assertEquals(deleted.getTitle().toUpperCase(), "ACCOUNT DELETED!", "No se elimino la cuenta");
        cuentaEliminada = true;
        ReportLogger.pass("Cuenta de prueba eliminada: " + user.email());
    }

    /** Si alguna etapa fallo, la cuenta se elimina por API para no dejar datos basura. */
    @AfterClass(alwaysRun = true)
    public void limpiarDatos() {
        if (!cuentaEliminada) {
            AccountApiClient.deleteAccount(user);
        }
    }
}
