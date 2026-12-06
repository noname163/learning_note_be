package com.learningnote.health;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.availability.ApplicationAvailability;
import org.springframework.boot.availability.ReadinessState;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.local-readiness.enabled", havingValue = "true")
class LocalReadiness {
    private final ApplicationAvailability availability;
    private final DataSource database;
    private final int port;
    private HttpServer server;

    LocalReadiness(ApplicationAvailability availability, DataSource database,
                   @Value("${app.local-readiness.port}") int port) {
        this.availability = availability;
        this.database = database;
        this.port = port;
    }

    @EventListener(ApplicationReadyEvent.class)
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 8);
        server.createContext("/ready", this::respond);
        server.start();
    }

    private void respond(HttpExchange request) throws IOException {
        try (request) {
            if (!"/ready".equals(request.getRequestURI().getRawPath())) {
                request.sendResponseHeaders(404, -1);
                return;
            }
            if (!"GET".equals(request.getRequestMethod())) {
                request.getResponseHeaders().set("Allow", "GET");
                request.sendResponseHeaders(405, -1);
                return;
            }
            boolean up = ready();
            byte[] body = (up ? "{\"status\":\"UP\"}" : "{\"status\":\"DOWN\"}")
                    .getBytes(StandardCharsets.UTF_8);
            request.getResponseHeaders().set("Content-Type", "application/json");
            request.getResponseHeaders().set("Cache-Control", "no-store");
            request.sendResponseHeaders(up ? 200 : 503, body.length);
            request.getResponseBody().write(body);
        }
    }

    private boolean ready() {
        if (availability.getReadinessState() != ReadinessState.ACCEPTING_TRAFFIC) {
            return false;
        }
        try (Connection connection = database.getConnection()) {
            return connection.isValid(2);
        } catch (SQLException error) {
            return false;
        }
    }

    InetSocketAddress address() {
        return server.getAddress();
    }

    @PreDestroy
    void stop() {
        if (server != null) {
            server.stop(0);
        }
    }
}
