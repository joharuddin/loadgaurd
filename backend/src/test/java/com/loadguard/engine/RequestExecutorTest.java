package com.loadguard.engine;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

class RequestExecutorTest {

    private static HttpServer server;
    private static ExecutorService serverPool;
    private static int port;
    private static final HttpClient CLIENT = RequestExecutor.newClient(Duration.ofSeconds(2));

    @BeforeAll
    static void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        port = server.getAddress().getPort();
        serverPool = Executors.newFixedThreadPool(4);
        server.setExecutor(serverPool);
        server.createContext("/fast", ex -> respond(ex, 200, "ok"));
        server.createContext("/error", ex -> respond(ex, 500, "boom"));
        server.createContext("/slow", ex -> {
            try {
                Thread.sleep(1500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            respond(ex, 200, "late");
        });
        server.start();
    }

    @AfterAll
    static void stopServer() {
        server.stop(0);
        serverPool.shutdownNow();
    }

    private static void respond(HttpExchange ex, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static RequestSpec spec(int port, String path, int timeoutMs) {
        return new RequestSpec(URI.create("http://127.0.0.1:" + port + path),
                "GET", Map.of(), null, Duration.ofMillis(timeoutMs));
    }

    // SHOULD RUN PROPERLY
    @Test
    void fastEndpointIsRecordedAsSuccess() {
        RequestResult r = new RequestExecutor(CLIENT, spec(port, "/fast", 2000)).execute();

        assertTrue(r.success());
        assertEquals(200, r.statusCode());
        assertFalse(r.timedOut());
        assertNull(r.error());
        assertTrue(r.latencyNanos() > 0);
    }

    // SHOULD FAIL (as a measured failure, not an exception)
    @Test
    void serverErrorIsRecordedAsFailure() {
        RequestResult r = new RequestExecutor(CLIENT, spec(port, "/error", 2000)).execute();

        assertFalse(r.success());
        assertEquals(500, r.statusCode());
        assertFalse(r.timedOut());
        assertEquals("HTTP 500", r.error());
    }

    // SHOULD FAIL: server takes 1500 ms, our timeout is 300 ms
    @Test
    void slowEndpointTimesOut() {
        RequestResult r = new RequestExecutor(CLIENT, spec(port, "/slow", 300)).execute();

        assertFalse(r.success());
        assertTrue(r.timedOut());
        assertEquals(0, r.statusCode());
        assertTrue(r.latencyMillis() >= 250 && r.latencyMillis() < 1400,
                "latency was " + r.latencyMillis());
    }

    // SHOULD FAIL: nothing is listening on this port
    @Test
    void connectionRefusedIsRecordedAsError() throws IOException {
        int closedPort;
        try (ServerSocket s = new ServerSocket(0)) {
            closedPort = s.getLocalPort();
        }

        RequestResult r = new RequestExecutor(CLIENT, spec(closedPort, "/fast", 2000)).execute();

        assertFalse(r.success());
        assertFalse(r.timedOut());
        assertEquals(0, r.statusCode());
        assertNotNull(r.error());
    }
}