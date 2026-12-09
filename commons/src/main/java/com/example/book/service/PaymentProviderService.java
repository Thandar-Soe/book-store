package com.example.book.service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.book.domain.Order;
import com.example.book.domain.OrderItem;
import com.example.book.dto.PaymentCheckout;

@Service
public class PaymentProviderService implements PaymentProvider {

    private final String secretKey;
    private final String mode;
    private final String publicUrl;

    public PaymentProviderService(
                                  @Value("${app.payment.stripe.secret-key:}") String secretKey,
                                  @Value("${app.payment.mode:demo}") String mode,
                                  @Value("${app.public-url:http://localhost:8080}") String publicUrl) {
        this.secretKey = secretKey;
        this.mode = mode;
        this.publicUrl = publicUrl.replaceAll("/$", "");
    }

    @Override
    public boolean isConfigured() {
        return "stripe".equalsIgnoreCase(mode) && secretKey != null && !secretKey.isBlank();
    }

    @Override
    public PaymentCheckout createCheckout(Order order) {
        if (!isConfigured()) {
            return new PaymentCheckout(
                    publicUrl + "/payment/demo-success?orderId=" + order.getId(),
                    "demo-" + order.getId()
            );
        }

        try {
            Map<String, String> fields = new LinkedHashMap<>();
            fields.put("mode", "payment");
            fields.put("client_reference_id", String.valueOf(order.getId()));
            fields.put("success_url", publicUrl + "/payment/success?orderId=" + order.getId()
                    + "&session_id={CHECKOUT_SESSION_ID}");
            fields.put("cancel_url", publicUrl + "/payment/cancel?orderId=" + order.getId());

            int lineIndex = 0;
            for (OrderItem item : order.getItems()) {
                String prefix = "line_items[" + lineIndex + "]";
                fields.put(prefix + "[quantity]", String.valueOf(item.getQuantity()));
                fields.put(prefix + "[price_data][currency]", "usd");
                fields.put(prefix + "[price_data][unit_amount]",
                        String.valueOf(item.getUnitPriceSnapshot().movePointRight(2).longValueExact()));
                fields.put(prefix + "[price_data][product_data][name]", item.getBookTitleSnapshot());
                lineIndex++;
            }

            String form = fields.entrySet().stream()
                    .map(entry -> encode(entry.getKey()) + "=" + encode(entry.getValue()))
                    .reduce((left, right) -> left + "&" + right)
                    .orElse("");

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.stripe.com/v1/checkout/sessions"))
                    .header("Authorization", "Bearer " + secretKey)
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(form))
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 400) {
                throw new IllegalStateException(jsonString(response.body(), "message", "Stripe checkout failed"));
            }

            return new PaymentCheckout(
                    jsonString(response.body(), "url", ""),
                    jsonString(response.body(), "id", "")
            );
        } catch (IllegalStateException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalStateException("Could not create payment checkout", ex);
        }
    }

    private String jsonString(String json, String key, String defaultValue) {
        String pattern = "\"" + key + "\":\"?([^\"]+)\"?";
        Matcher matcher = Pattern.compile(pattern).matcher(json);
        return matcher.find() ? matcher.group(1) : defaultValue;
    }

    @Override
    public boolean verifyPayment(String providerReference, Long orderId) {
        if (!isConfigured()) {
            return providerReference != null && providerReference.equals("demo-" + orderId);
        }

        if (providerReference == null || providerReference.isBlank()) {
            return false;
        }

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.stripe.com/v1/checkout/sessions/" + encode(providerReference)))
                    .header("Authorization", "Bearer " + secretKey)
                    .GET()
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                return false;
            }

            String responseBody = response.body();
            return "paid".equals(jsonString(responseBody, "payment_status", ""))
                    && String.valueOf(orderId).equals(jsonString(responseBody, "client_reference_id", ""));
        } catch (Exception ex) {
            return false;
        }
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
