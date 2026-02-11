package com.metals.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class MetalsClient {
    private static final String DEFAULT_BASE_URL = "https://metals-api.com/api";
    private final String apiKey;
    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public MetalsClient(String apiKey) {
        this(apiKey, DEFAULT_BASE_URL, Duration.ofSeconds(10));
    }

    public MetalsClient(String apiKey, String baseUrl, Duration timeout) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("MetalsClient: apiKey is required");
        }
        this.apiKey = apiKey;
        this.baseUrl = baseUrl != null ? baseUrl : DEFAULT_BASE_URL;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(timeout)
                .build();
    }

    private Map<String, Object> request(String path, Map<String, ?> params) {
        try {
            URI uri = buildUri(path, params);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            String body = response.body();
            Map<String, Object> json = objectMapper.readValue(body, Map.class);

            Object success = json.get("success");
            if (status >= 400 || Boolean.FALSE.equals(success)) {
                Map<String, Object> error = (Map<String, Object>) json.getOrDefault("error", Map.of());
                Object code = error.get("code");
                String info = (String) error.getOrDefault("info", "Metals-API error");
                throw new MetalsApiException(info, status, code, json);
            }

            return json;
        } catch (IOException | InterruptedException e) {
            throw new MetalsApiException("Network or parsing error while calling Metals-API", null, null, e);
        }
    }

    private URI buildUri(String path, Map<String, ?> params) {
        StringBuilder sb = new StringBuilder();
        // Normalizar baseUrl: remover barra final si existe
        String normalizedBaseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        sb.append(normalizedBaseUrl);
        
        // Normalizar path: asegurar que empiece con /
        String normalizedPath = path.startsWith("/") ? path : "/" + path;
        sb.append(normalizedPath);

        Map<String, Object> allParams = new HashMap<>();
        if (params != null) {
            for (Map.Entry<String, ?> entry : params.entrySet()) {
                if (entry.getValue() != null) {
                    allParams.put(entry.getKey(), entry.getValue());
                }
            }
        }
        allParams.put("access_key", apiKey);

        if (!allParams.isEmpty()) {
            sb.append("?");
            boolean first = true;
            for (Map.Entry<String, Object> entry : allParams.entrySet()) {
                if (!first) {
                    sb.append("&");
                }
                first = false;
                sb.append(entry.getKey())
                  .append("=")
                  .append(encode(String.valueOf(entry.getValue())));
            }
        }

        return URI.create(sb.toString());
    }

    private String encode(String value) {
        return java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8);
    }

    // -------- Public API (métodos cómodos) --------

    public Map<String, Object> getLatest(String base, String symbols) {
        Map<String, String> params = new HashMap<>();
        if (base != null) params.put("base", base);
        if (symbols != null) params.put("symbols", symbols);
        return request("/latest", params);
    }

    public Map<String, Object> getHistorical(String date, String base, String symbols) {
        Map<String, String> params = new HashMap<>();
        if (base != null) params.put("base", base);
        if (symbols != null) params.put("symbols", symbols);
        return request("/historical/" + date, params);
    }

    public Map<String, Object> getTimeSeries(String startDate, String endDate, String base, String symbols) {
        Map<String, String> params = new HashMap<>();
        params.put("start_date", startDate);
        params.put("end_date", endDate);
        if (base != null) params.put("base", base);
        if (symbols != null) params.put("symbols", symbols);
        return request("/timeseries", params);
    }

    public Map<String, Object> getFluctuation(String startDate, String endDate, String base, String symbols) {
        Map<String, String> params = new HashMap<>();
        params.put("start_date", startDate);
        params.put("end_date", endDate);
        if (base != null) params.put("base", base);
        if (symbols != null) params.put("symbols", symbols);
        return request("/fluctuation", params);
    }

    public Map<String, Object> convert(String from, String to, double amount, String date) {
        Map<String, String> params = new HashMap<>();
        params.put("from", from);
        params.put("to", to);
        params.put("amount", Double.toString(amount));
        if (date != null) params.put("date", date);
        return request("/convert", params);
    }

    public Map<String, Object> getSymbols() {
        return request("/symbols", Map.of());
    }

    // Cuando implementes el endpoint de seasonality:
    public Map<String, Object> getSeasonality(String symbol, String groupBy, Integer years) {
        Map<String, Object> params = new HashMap<>();
        params.put("symbol", symbol);
        params.put("group_by", groupBy); // month|week|dow
        if (years != null) params.put("years", years);
        return request("/seasonality", params);
    }
}
