package com.trading.service;

import com.trading.model.PriceTick;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PriceWebSocketHandler {

    private final Map<String, PriceTick> priceMap = new ConcurrentHashMap<>();

    public void handleMessage(String message) {
        System.out.println("📩 WS Message: " + message);

        String symbol = extractValue(message, "symbol");
        if (symbol == null) symbol = extractValue(message, "Symbol");
        if (symbol == null) symbol = extractValue(message, "s");
        if (symbol == null) symbol = extractValue(message, "instrument");

        Double price = extractDouble(message, "price");
        if (price == null) price = extractDouble(message, "lastPrice");
        if (price == null) price = extractDouble(message, "last");
        if (price == null) price = extractDouble(message, "bid");
        if (price == null) price = extractDouble(message, "ask");
        if (price == null) price = extractDouble(message, "p");

        if (symbol == null || symbol.isBlank() || price == null || price <= 0) {
            System.out.println("⚠️ Ignored invalid price message");
            return;
        }

        updatePrice(symbol, price);
    }

    private void updatePrice(String symbol, double price) {
        priceMap.compute(symbol, (key, existing) -> {
            if (existing == null) {
                PriceTick tick = new PriceTick();
                tick.setSymbol(symbol);
                tick.setLastPrice(price);
                tick.setHigh(price);
                tick.setLow(price);
                return tick;
            }

            existing.setLastPrice(price);

            if (price > existing.getHigh()) {
                existing.setHigh(price);
            }

            if (price < existing.getLow()) {
                existing.setLow(price);
            }

            return existing;
        });
    }

    private String extractValue(String json, String key) {
        try {
            String pattern = "\"" + key + "\"";
            int keyIndex = json.indexOf(pattern);
            if (keyIndex == -1) return null;

            int colonIndex = json.indexOf(":", keyIndex);
            if (colonIndex == -1) return null;

            int firstQuote = json.indexOf("\"", colonIndex + 1);
            if (firstQuote == -1) return null;

            int secondQuote = json.indexOf("\"", firstQuote + 1);
            if (secondQuote == -1) return null;

            return json.substring(firstQuote + 1, secondQuote);
        } catch (Exception e) {
            return null;
        }
    }

    private Double extractDouble(String json, String key) {
        try {
            String pattern = "\"" + key + "\"";
            int keyIndex = json.indexOf(pattern);
            if (keyIndex == -1) return null;

            int colonIndex = json.indexOf(":", keyIndex);
            if (colonIndex == -1) return null;

            int start = colonIndex + 1;
            while (start < json.length() && (json.charAt(start) == ' ' || json.charAt(start) == '"')) {
                start++;
            }

            int end = start;
            while (end < json.length()) {
                char ch = json.charAt(end);
                if ((ch >= '0' && ch <= '9') || ch == '.' || ch == '-') {
                    end++;
                } else {
                    break;
                }
            }

            return Double.parseDouble(json.substring(start, end));
        } catch (Exception e) {
            return null;
        }
    }

    public Double getPrice(String symbol) {
        PriceTick tick = priceMap.get(symbol);
        return tick != null ? tick.getLastPrice() : 0.0;
    }

    public Map<String, PriceTick> getLatestPrices() {
        return priceMap;
    }
    public void updateManualPrice(String symbol, double price) {
        updatePrice(symbol, price);
    }
}