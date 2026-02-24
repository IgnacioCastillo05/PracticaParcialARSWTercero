package com.api.parcial.sockets;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Cliente de prueba concurrente para EchoServer (o cualquier servidor de sockets).
 *
 * Lanza N hilos simultáneos, cada uno abre una conexión, envía mensajes
 * y mide el tiempo de respuesta. Útil para demostrar pruebas de concurrencia.
 *
 * USO:
 *   javac ConcurrentSocketClient.java
 *   java ConcurrentSocketClient
 *   java ConcurrentSocketClient localhost 8080 10 5
 *                                ^host    ^port ^hilos ^mensajes_por_hilo
 */
public class ConcurrentSocketClient {

    private static final String DEFAULT_HOST     = "localhost";
    private static final int    DEFAULT_PORT     = 8080;
    private static final int    DEFAULT_THREADS  = 10;
    private static final int    DEFAULT_MESSAGES = 3;

    private static final AtomicInteger successCount = new AtomicInteger(0);
    private static final AtomicInteger failCount    = new AtomicInteger(0);

    public static void main(String[] args) throws InterruptedException {
        String host        = args.length > 0 ? args[0] : DEFAULT_HOST;
        int    port        = args.length > 1 ? Integer.parseInt(args[1]) : DEFAULT_PORT;
        int    threadCount = args.length > 2 ? Integer.parseInt(args[2]) : DEFAULT_THREADS;
        int    msgCount    = args.length > 3 ? Integer.parseInt(args[3]) : DEFAULT_MESSAGES;

        System.out.println("═".repeat(55));
        System.out.println("  CLIENTE SOCKET CONCURRENTE");
        System.out.println("═".repeat(55));
        System.out.printf("  Servidor: %s:%d%n", host, port);
        System.out.printf("  Hilos:    %d%n", threadCount);
        System.out.printf("  Mensajes por hilo: %d%n", msgCount);
        System.out.println("═".repeat(55));

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<ClientResult>> futures = new ArrayList<>();

        long globalStart = System.currentTimeMillis();

        // Lanzar todos los hilos al mismo tiempo
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i + 1;
            futures.add(executor.submit(
                () -> runClient(host, port, threadId, msgCount)
            ));
        }

        // Recolectar resultados
        List<ClientResult> results = new ArrayList<>();
        for (Future<ClientResult> f : futures) {
            try {
                results.add(f.get());
            } catch (ExecutionException e) {
                System.err.println("Error en hilo: " + e.getMessage());
            }
        }

        long totalMs = System.currentTimeMillis() - globalStart;
        executor.shutdown();

        // Mostrar tabla de resultados
        printResults(results, totalMs);
    }

    /**
     * Abre una conexión socket, envía mensajes y mide tiempos.
     *
     * @param host     Host del servidor
     * @param port     Puerto del servidor
     * @param threadId Identificador del hilo
     * @param msgCount Número de mensajes a enviar
     * @return {@link ClientResult} con estadísticas de esta conexión
     */
    private static ClientResult runClient(String host, int port,
                                          int threadId, int msgCount) {
        long start = System.currentTimeMillis();
        List<String> responses = new ArrayList<>();

        try (
            Socket socket         = new Socket(host, port);
            PrintWriter out       = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in     = new BufferedReader(
                                        new InputStreamReader(socket.getInputStream()))
        ) {
            // Leer mensaje de bienvenida
            in.readLine();

            // Enviar N mensajes y leer respuestas
            for (int i = 1; i <= msgCount; i++) {
                String msg = "Hilo-" + threadId + " mensaje-" + i;
                out.println(msg);
                String response = in.readLine();
                responses.add(response);
            }

            // Cerrar conexión limpiamente
            out.println("salir");
            in.readLine(); // leer "Hasta luego"

            long ms = System.currentTimeMillis() - start;
            successCount.incrementAndGet();
            return new ClientResult(threadId, true, ms, responses, null);

        } catch (IOException e) {
            long ms = System.currentTimeMillis() - start;
            failCount.incrementAndGet();
            return new ClientResult(threadId, false, ms, responses, e.getMessage());
        }
    }

    /**
     * Imprime la tabla de resultados en consola.
     */
    private static void printResults(List<ClientResult> results, long totalMs) {
        System.out.printf("%n%-6s %-8s %-10s %s%n", "Hilo", "Estado", "Tiempo", "Última respuesta");
        System.out.println("─".repeat(55));

        for (ClientResult r : results) {
            if (r.success) {
                String last = r.responses.isEmpty() ? "-"
                        : r.responses.get(r.responses.size() - 1);
                System.out.printf("%-6d %-8s %-10s %s%n",
                        r.threadId, "✓ OK", r.durationMs + "ms", last);
            } else {
                System.out.printf("%-6d %-8s %-10s %s%n",
                        r.threadId, "✗ FAIL", r.durationMs + "ms",
                        r.error != null ? r.error : "error");
            }
        }

        long minMs = results.stream().mapToLong(r -> r.durationMs).min().orElse(0);
        long maxMs = results.stream().mapToLong(r -> r.durationMs).max().orElse(0);
        double avg = results.stream().mapToLong(r -> r.durationMs).average().orElse(0);

        System.out.println("─".repeat(55));
        System.out.printf("Exitosos: %d | Fallidos: %d%n",
                successCount.get(), failCount.get());
        System.out.printf("Tiempos: min=%dms  max=%dms  avg=%.0fms%n", minMs, maxMs, avg);
        System.out.printf("Tiempo total concurrente: %d ms%n", totalMs);
        System.out.println("═".repeat(55));
    }

    // ── Record de resultado por hilo ──────────────────────────────────────────

    static class ClientResult {
        final int          threadId;
        final boolean      success;
        final long         durationMs;
        final List<String> responses;
        final String       error;

        ClientResult(int threadId, boolean success, long durationMs,
                     List<String> responses, String error) {
            this.threadId   = threadId;
            this.success    = success;
            this.durationMs = durationMs;
            this.responses  = responses;
            this.error      = error;
        }
    }
}