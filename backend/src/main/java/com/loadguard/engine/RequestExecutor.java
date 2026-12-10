package com.loadguard.engine;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

public class RequestExecutor {

    private final HttpClient client;
    private final HttpRequest request;
    private final AtomicLong idSequence = new AtomicLong();

    public RequestExecutor(HttpClient client, RequestSpec spec) {
        this.client = client;
        this.request = buildRequest(spec);   // built once, reused for every send
    }

    public static HttpClient newClient(Duration connectTimeout) {
        return HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .followRedirects(HttpClient.Redirect.NEVER) // redirects must be re-validated (SSRF)
                .version(HttpClient.Version.HTTP_1_1)       // predictable behaviour for benchmarks
                .build();
    }

    public RequestResult execute() {
        long id = idSequence.incrementAndGet();
        long start = System.nanoTime();
        try {
            HttpResponse<Void> response =
                    client.send(request, HttpResponse.BodyHandlers.discarding());
            long end = System.nanoTime();
            int status = response.statusCode();
            boolean ok = status >= 200 && status < 300;   // temporary rule; configurable later
            return new RequestResult(id, start, end, status, ok, false,
                    ok ? null : "HTTP " + status);
        } catch (HttpTimeoutException e) {                // includes connect timeouts
            return new RequestResult(id, start, System.nanoTime(), 0, false, true,
                    "Request timed out");
        } catch (IOException e) {                         // refused, reset, DNS failure...
            return new RequestResult(id, start, System.nanoTime(), 0, false, false,
                    describe(e));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();           // keep the interrupt flag for the caller
            return new RequestResult(id, start, System.nanoTime(), 0, false, false,
                    "Interrupted");
        }
    }

    private static HttpRequest buildRequest(RequestSpec spec) {
        HttpRequest.BodyPublisher publisher =
                (spec.body() == null || spec.body().isBlank())
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(spec.body());
        HttpRequest.Builder builder = HttpRequest.newBuilder(spec.uri())
                .timeout(spec.timeout())
                .method(spec.method(), publisher);
        spec.headers().forEach(builder::header);
        return builder.build();
    }

    private static String describe(IOException e) {
        String msg = e.getMessage();
        return e.getClass().getSimpleName() + (msg == null ? "" : ": " + msg);
    }
}