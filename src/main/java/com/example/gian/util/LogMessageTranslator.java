package com.example.gian.util;

import java.util.Map;

/**
 * Converts system events into structured observability data
 * for Grafana + Elasticsearch dashboards.
 */
public class LogMessageTranslator {

    // =========================
    // MESSAGE MAP
    // =========================
    private static final Map<String, String> MESSAGE_MAP = Map.ofEntries(

            Map.entry("LOGIN_SUCCESS", "User logged in successfully."),
            Map.entry("LOGIN_FAILED", "Login attempt failed due to invalid credentials."),

            Map.entry("ORDER_CREATED", "Order has been created and is being processed."),
            Map.entry("ORDER_FAILED", "Order processing failed."),
            Map.entry("ORDER_CANCELLED", "Order was cancelled by the user."),

            Map.entry("PAYMENT_COMPLETED", "Payment completed successfully."),
            Map.entry("PAYMENT_FAILED", "Payment transaction failed."),

            Map.entry("CONNECTION_FAILED", "Database connection failed."),
            Map.entry("CONNECTION_POOL_LOW", "Database is under heavy load."),
            Map.entry("QUERY_TIMEOUT", "Database query timed out."),

            Map.entry("SLOW_RESPONSE", "System response is slower than expected."),
            Map.entry("HIGH_MEMORY", "High memory usage detected."),
            Map.entry("HIGH_CPU", "High CPU usage detected."),

            Map.entry("TRAFFIC_SPIKE", "Unusual traffic spike detected."),
            Map.entry("SYSTEM_DEGRADATION", "System performance degradation detected."),
            Map.entry("HIGH_ERROR_RATE", "High error rate detected."),

            Map.entry("USER_PURCHASE", "User purchase completed successfully."),
            Map.entry("STOCK_UPDATED", "Inventory stock updated successfully."),

            Map.entry("EXCEPTION", "Unexpected system error occurred."),
            Map.entry("NULL_POINTER", "Null pointer exception occurred."),
            Map.entry("SERVICE_FAILURE", "Service temporarily unavailable.")
    );

    // =========================
    // SEVERITY
    // =========================
    public static String getSeverity(String event) {

        return switch (event) {

            case "LOGIN_FAILED",
                 "PAYMENT_FAILED",
                 "CONNECTION_FAILED",
                 "SERVICE_FAILURE",
                 "EXCEPTION",
                 "NULL_POINTER" -> "ERROR";

            case "HIGH_MEMORY",
                 "HIGH_CPU",
                 "SLOW_RESPONSE",
                 "CONNECTION_POOL_LOW",
                 "SYSTEM_DEGRADATION" -> "WARN";

            case "TRAFFIC_SPIKE",
                 "HIGH_ERROR_RATE" -> "CRITICAL";

            default -> "INFO";
        };
    }

    // =========================
    // CATEGORY
    // =========================
    public static String getCategory(String event) {

        return switch (event) {

            case "LOGIN_SUCCESS", "LOGIN_FAILED" -> "AUTH";

            case "ORDER_CREATED", "ORDER_FAILED", "ORDER_CANCELLED" -> "ORDER";

            case "PAYMENT_COMPLETED", "PAYMENT_FAILED" -> "PAYMENT";

            case "CONNECTION_FAILED", "CONNECTION_POOL_LOW", "QUERY_TIMEOUT" -> "DATABASE";

            case "HIGH_MEMORY", "HIGH_CPU", "SLOW_RESPONSE" -> "SYSTEM";

            case "TRAFFIC_SPIKE", "SYSTEM_DEGRADATION", "HIGH_ERROR_RATE" -> "ALERT";

            case "USER_PURCHASE", "STOCK_UPDATED" -> "BUSINESS";

            default -> "GENERAL";
        };
    }

    // =========================
    // HUMAN MESSAGE
    // =========================
    public static String translate(String event) {
        return MESSAGE_MAP.getOrDefault(event, "Event processed successfully.");
    }

    // =========================
    // 🔥 FINAL GRAFANA + IP READY FORMAT
    // =========================
    public static String enrich(
            String service,
            String event,
            String traceId,
            String userId,
            String ip
    ) {

        return String.format(
                "service=%s event=%s severity=%s category=%s ip=%s traceId=%s userId=%s message=\"%s\"",
                service,
                event,
                getSeverity(event),
                getCategory(event),
                ip == null ? "N/A" : ip,
                traceId,
                userId == null ? "N/A" : userId,
                translate(event)
        );
    }
}