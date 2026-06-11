package com.example.gian.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.PostConstruct;

import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class TestController {

    private static final Logger log =
            LoggerFactory.getLogger(TestController.class);

    @PostConstruct
    public void init() {
        System.out.println("🔥 TestController started successfully and is ready to handle requests");
    }

    // =========================
    // TEST API
    // =========================
    @GetMapping("/test")
    public String test(HttpServletRequest request) {

        String traceId = UUID.randomUUID().toString().substring(0, 8);
        String ip = getClientIp(request);

        log.info(
                "service=API event=TEST_ENDPOINT severity=INFO status=SUCCESS ip={} traceId={} message=Test endpoint executed successfully",
                ip, traceId
        );

        return "Hello from Test API";
    }

    // =========================
    // LOGIN API
    // =========================
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        HttpServletRequest request) {

        String traceId = UUID.randomUUID().toString().substring(0, 8);
        String ip = getClientIp(request);

        log.info(
                "service=AUTH event=LOGIN_REQUEST severity=INFO status=SUCCESS user={} ip={} traceId={} message=User login processed successfully",
                username, ip, traceId
        );

        return "Login successful for " + username;
    }

    // =========================
    // USER FETCH API
    // =========================
    @GetMapping("/user/{id}")
    public String getUser(@PathVariable int id,
                          HttpServletRequest request) {

        String traceId = UUID.randomUUID().toString().substring(0, 8);
        String ip = getClientIp(request);

        log.info(
                "service=USER event=FETCH_USER severity=INFO status=SUCCESS userId={} ip={} traceId={} message=User data fetched successfully",
                id, ip, traceId
        );

        return "User details for ID: " + id;
    }

    // =========================
    // ORDER API
    // =========================
    @PostMapping("/order")
    public String createOrder(@RequestParam String item,
                              @RequestParam int qty,
                              HttpServletRequest request) {

        String traceId = UUID.randomUUID().toString().substring(0, 8);
        String ip = getClientIp(request);

        log.info(
                "service=ORDER event=CREATE_ORDER severity=INFO status=SUCCESS item={} qty={} ip={} traceId={} message=Order created successfully",
                item, qty, ip, traceId
        );

        return "Order created for " + item;
    }

    // =========================
    // DELETE API
    // =========================
    @DeleteMapping("/delete/{id}")
    public String delete(@PathVariable int id,
                         HttpServletRequest request) {

        String traceId = UUID.randomUUID().toString().substring(0, 8);
        String ip = getClientIp(request);

        log.warn(
                "service=USER event=DELETE_USER severity=WARN status=SUCCESS userId={} ip={} traceId={} message=User deleted successfully",
                id, ip, traceId
        );

        return "Deleted ID: " + id;
    }

    // =========================
    // HEALTH CHECK
    // =========================
    @GetMapping("/health")
    public String health() {

        log.info(
                "service=SYSTEM event=HEALTH_CHECK severity=INFO status=SUCCESS message=System is running normally"
        );

        return "Application is running fine";
    }

    // =========================
    // IP EXTRACTION METHOD
    // =========================
    private String getClientIp(HttpServletRequest request) {

        String ip = request.getHeader("X-Forwarded-For");

        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }

        return ip;
    }
}