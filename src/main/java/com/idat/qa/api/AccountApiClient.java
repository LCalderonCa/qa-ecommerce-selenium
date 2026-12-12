package com.idat.qa.api;

import com.idat.qa.config.ConfigReader;
import com.idat.qa.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ProxySelector;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Cliente de la API publica de automationexercise.com.
 * <p>
 * Se usa SOLO para preparar y limpiar datos de prueba (crear un usuario existente
 * para los casos negativos y eliminar las cuentas creadas), de modo que las pruebas
 * de interfaz sean independientes entre si y no dejen basura en el sistema.
 */
public final class AccountApiClient {

    private static final Logger LOG = LoggerFactory.getLogger(AccountApiClient.class);
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .proxy(ProxySelector.getDefault())
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    private AccountApiClient() {
    }

    /** API 11: POST /api/createAccount. Devuelve true si responseCode = 201. */
    public static boolean createAccount(User user) {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("name", user.name());
        form.put("email", user.email());
        form.put("password", user.password());
        form.put("title", user.title());
        form.put("birth_date", user.birthDay());
        form.put("birth_month", user.birthMonth());
        form.put("birth_year", user.birthYear());
        form.put("firstname", user.firstName());
        form.put("lastname", user.lastName());
        form.put("company", user.company());
        form.put("address1", user.address1());
        form.put("address2", user.address2());
        form.put("country", user.country());
        form.put("zipcode", user.zipcode());
        form.put("state", user.state());
        form.put("city", user.city());
        form.put("mobile_number", user.mobileNumber());
        return send("POST", "/api/createAccount", form, 201);
    }

    /** API 12: DELETE /api/deleteAccount. Devuelve true si responseCode = 200. */
    public static boolean deleteAccount(User user) {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("email", user.email());
        form.put("password", user.password());
        return send("DELETE", "/api/deleteAccount", form, 200);
    }

    private static boolean send(String method, String path, Map<String, String> form, int expectedCode) {
        String body = form.entrySet().stream()
                .map(e -> encode(e.getKey()) + "=" + encode(e.getValue()))
                .collect(Collectors.joining("&"));
        HttpRequest request = HttpRequest.newBuilder(URI.create(ConfigReader.baseUrl() + path))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .method(method, HttpRequest.BodyPublishers.ofString(body))
                .build();
        try {
            HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
            // La API devuelve HTTP 200 y el codigo real en el JSON: {"responseCode": 201, ...}
            String json = response.body().replace(" ", "");
            boolean ok = json.contains("\"responseCode\":" + expectedCode);
            LOG.info("API {} {} -> {}", method, path, response.body());
            return ok;
        } catch (IOException e) {
            LOG.warn("Fallo la llamada a la API {} {}: {}", method, path, e.getMessage());
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }
}
