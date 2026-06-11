package com.example.gian.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

@Component
public class LogGenerator {

    private static final Logger log =
            LoggerFactory.getLogger(LogGenerator.class);

    private final Random random = new Random();

    private int errorCount = 0;
    private int warningCount = 0;

    @Scheduled(fixedRate = 5000)
    public void generateLogs() {

        errorCount = 0;
        warningCount = 0;

        int burst = random.nextInt(6);

        for (int i = 0; i <= burst; i++) {

            String traceId = UUID.randomUUID().toString().substring(0, 8);
            String userId = "User-" + random.nextInt(999);
            String ip = getRandomIp();
            int amount = 100 + random.nextInt(900);

            int type = random.nextInt(12);

            switch (type) {

                // =========================
                // 🟢 INFO LOGS
                // =========================
                case 0 -> log.info(
                        "service=AUTH event=LOGIN_SUCCESS severity=INFO status=SUCCESS userId={} ip={} traceId={} message=\"User logged in successfully\"",
                        userId, ip, traceId);

                case 1 -> log.info(
                        "service=ORDER event=ORDER_CREATED severity=INFO status=SUCCESS userId={} ip={} traceId={} message=\"Order created successfully\"",
                        userId, ip, traceId);

                case 2 -> log.info(
                        "service=PAYMENT event=PAYMENT_COMPLETED severity=INFO status=SUCCESS userId={} ip={} amount={} traceId={} message=\"Payment completed successfully\"",
                        userId, ip, amount, traceId);

                case 3 -> log.info(
                        "service=INVENTORY event=STOCK_UPDATED severity=INFO status=SUCCESS traceId={} message=\"Inventory updated successfully\"",
                        traceId);

                case 4 -> log.info(
                        "service=BUSINESS event=USER_PURCHASE severity=INFO status=SUCCESS userId={} ip={} amount={} traceId={} message=\"User purchase completed\"",
                        userId, ip, amount, traceId);

                // =========================
                // 🟡 WARNINGS
                // =========================
                case 5 -> {
                    warningCount++;
                    log.warn(
                            "service=SYSTEM event=SLOW_RESPONSE severity=WARN status=DEGRADED ip={} traceId={} latencyMs={} message=\"System response is slower than normal\"",
                            ip, traceId, 500 + random.nextInt(2000));
                }

                case 6 -> {
                    warningCount++;
                    log.warn(
                            "service=SYSTEM event=HIGH_MEMORY severity=WARN status=DEGRADED ip={} traceId={} memory={} message=\"High memory usage detected\"",
                            ip, traceId, 70 + random.nextInt(25));
                }

                case 7 -> {
                    warningCount++;
                    log.warn(
                            "service=DATABASE event=CONNECTION_POOL_LOW severity=WARN status=DEGRADED ip={} traceId={} message=\"Database connection pool running low\"",
                            ip, traceId);
                }

                // =========================
                // 🔴 ERRORS
                // =========================
                case 8 -> {
                    errorCount++;
                    log.error(
                            "service=DATABASE event=CONNECTION_FAILED severity=ERROR status=FAILED ip={} traceId={} message=\"Database connection failed\"",
                            ip, traceId);
                }

                case 9 -> {
                    errorCount++;
                    log.error(
                            "service=PAYMENT event=PAYMENT_FAILED severity=ERROR status=FAILED userId={} ip={} traceId={} message=\"Payment transaction failed\"",
                            userId, ip, traceId);
                }

                case 10 -> {
                    errorCount++;
                    try {
                        throw new RuntimeException("Order processing exception");
                    } catch (Exception e) {
                        log.error(
                                "service=ORDER event=EXCEPTION severity=ERROR status=FAILED ip={} traceId={} message=\"{}\"",
                                ip, traceId, e.getMessage());
                    }
                }

                // =========================
                // 🔵 DEBUG
                // =========================
                case 11 -> log.debug(
                        "service=AUTH event=TOKEN_VALIDATION severity=DEBUG ip={} traceId={} message=\"Validating authentication token\"",
                        ip, traceId);
            }

            try {
                Thread.sleep(random.nextInt(250));
            } catch (InterruptedException ignored) {}
        }

        // =========================
        // 🚨 ALERTS (IMPORTANT FOR GRAFANA)
        // =========================

        if (errorCount >= 2) {
            log.error(
                    "service=ALERT event=HIGH_ERROR_RATE severity=CRITICAL status=ALERT errorCount={} time={} message=\"High error rate detected\"",
                    errorCount, LocalDateTime.now());
        }

        if (warningCount >= 2) {
            log.warn(
                    "service=ALERT event=DEGRADATION severity=WARN status=ALERT warningCount={} time={} message=\"System performance degradation detected\"",
                    warningCount, LocalDateTime.now());
        }

        if (burst >= 4) {
            log.warn(
                    "service=ALERT event=TRAFFIC_SPIKE severity=WARN status=ALERT burstLevel={} message=\"Traffic spike detected\"",
                    burst);
        }

        // =========================
        // SYSTEM HEALTH (DASHBOARD METRICS)
        // =========================
        log.info(
                "service=SYSTEM event=HEALTH_CHECK severity=INFO cpu={} memory={} status=OK message=\"System health check completed\"",
                40 + random.nextInt(30),
                50 + random.nextInt(40));

        // =========================
        // RETRY SIMULATION
        // =========================
        if (random.nextInt(10) > 7) {
            log.warn(
                    "service=SYSTEM event=RETRY severity=WARN status=RETRYING message=\"Request failed initially, retry started\"");
            log.info(
                    "service=SYSTEM event=RETRY_SUCCESS severity=INFO status=SUCCESS message=\"Retry completed successfully\"");
        }
    }

    // =========================
    // IP GENERATOR (SIMULATION)
    // =========================
    private String getRandomIp() {
        return (random.nextInt(255) + 1) + "." +
               random.nextInt(255) + "." +
               random.nextInt(255) + "." +
               random.nextInt(255);
    }
}