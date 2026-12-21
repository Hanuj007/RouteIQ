package com.routeiq.backend.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

@RestController
@RequestMapping("/api")
public class BackendController {

    @Value("${routeiq.instance-id}")
    private String instanceId;

    @Value("${routeiq.response-delay}")
    private long responseDelay;

    private final AtomicBoolean failureEnabled =
            new AtomicBoolean(false);

    // 1. Basic API
    @GetMapping("/hello")
    public Map<String, String> hello() {

        return Map.of(
                "message", "Hello from RouteIQ",
                "instance", instanceId
        );
    }

    // 2. Identify backend instance
    @GetMapping("/instance")
    public Map<String, Object> getInstance() {

        return Map.of(
                "instanceId", instanceId,
                "port", System.getProperty("server.port", "configured"),
                "status", "RUNNING"
        );
    }

    // 3. Simulate different response times
    @GetMapping("/delay")
    public ResponseEntity<?> delay() throws InterruptedException {

        Thread.sleep(responseDelay);

        return ResponseEntity.ok(
                Map.of(
                        "instance", instanceId,
                        "delayMs", responseDelay,
                        "message", "Delayed response completed"
                )
        );
    }

    // 4. Controlled failure
    @GetMapping("/work")
    public ResponseEntity<?> processRequest()
            throws InterruptedException {

        if (failureEnabled.get()) {

            return ResponseEntity.status(503).body(
                    Map.of(
                            "instance", instanceId,
                            "error", "Simulated backend failure"
                    )
            );
        }

        Thread.sleep(responseDelay);

        return ResponseEntity.ok(
                Map.of(
                        "instance", instanceId,
                        "message", "Request processed successfully"
                )
        );
    }

    // 5. Enable or disable failure simulation
    @PostMapping("/admin/failure")
    public Map<String, Object> simulateFailure(
            @RequestParam boolean enabled) {

        failureEnabled.set(enabled);

        return Map.of(
                "instance", instanceId,
                "failureEnabled", enabled
        );
    }
}