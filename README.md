# QA E-commerce – Automatización del flujo de ventas

Proyecto final de **Calidad de Software (IDAT)**: automatización con **Java 17 + Selenium WebDriver 4 + TestNG**, usando el patrón **Page Object Model (POM)**.

- **Aplicación bajo prueba:** https://automationexercise.com
- **Flujo automatizado:** creación de usuario → inicio de sesión → carrito → checkout y pago
- **Casos negativos:** 13 escenarios (login, registro y checkout), con validación (`assert`) y registro del mensaje de error del sistema
- **Navegadores:** Google Chrome y Microsoft Edge (últimas versiones) en paralelo; Mozilla Firefox opcional
- **Drivers:** los gestiona automáticamente **Selenium Manager**, no hay que descargarlos
- **Esperas:** solo esperas dinámicas (`WebDriverWait`); no se usa `Thread.sleep`
- **Evidencias:** reporte HTML (ExtentReports) con capturas en `target/reports/`

## Requisitos
| Herramienta | Versión |
|---|---|
| JDK | 17 o superior |
| Apache Maven | 3.8 o superior |
| Google Chrome | Última versión |
| Microsoft Edge | Última versión |
| Mozilla Firefox (opcional) | Última versión |
| Internet | Acceso a automationexercise.com y a Maven Central |

## Ejecución
```bash
# Todas las pruebas en Chrome y Edge en paralelo (por defecto)
mvn clean test

# Un solo navegador
mvn clean test -Dsuite=single-browser -Dbrowser=chrome
mvn clean test -Dsuite=single-browser -Dbrowser=edge

# Chrome, Edge y Firefox en paralelo
mvn clean test -Dsuite=todos-navegadores

# Solo Firefox
mvn clean test -Dsuite=single-browser -Dbrowser=firefox

# Solo el flujo de venta (Chrome + Edge)
mvn clean test -Dsuite=e2e

# Solo los casos negativos
mvn clean test -Dsuite=negativos -Dbrowser=edge

# Sin ventana visible (modo headless)
mvn clean test -Dheadless=true
```

El reporte se genera en `target/reports/Reporte_Automatizacion_<fecha>.html`.

## Estructura
```
src/main/java/com/idat/qa
├── api/          AccountApiClient      (crea y limpia datos de prueba por API)
├── config/       ConfigReader          (config.properties y -D)
├── driver/       BrowserType, DriverFactory, DriverManager (ThreadLocal)
├── model/        User, PaymentCard
├── pages/        BasePage + Page Objects (Home, Login, AccountInformation, AccountCreated,
│                 AccountDeleted, Products, Cart, Checkout, Payment, OrderPlaced)
│   └── components/HeaderComponent
└── utils/        TestDataFactory, ScreenshotUtils
src/test/java/com/idat/qa
├── base/         BaseTest
├── listeners/    TestListener, RetryAnalyzer, RetryTransformer
├── reports/      ExtentManager, ReportBridge, ReportLogger
└── tests/        FlujoVentaE2ETest, LoginNegativoTest, RegistroNegativoTest, CheckoutNegativoTest
src/test/resources
├── config.properties
└── suites/       cross-browser.xml, todos-navegadores.xml, single-browser.xml, e2e.xml, negativos.xml
```

En el documento PDF de instrucciones está la guía completa, con la solución de problemas.
