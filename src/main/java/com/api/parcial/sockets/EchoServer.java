package com.api.parcial.sockets;

import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Servidor de eco concurrente usando Sockets puros de Java.
 *
 * Recibe un mensaje de cada cliente y responde con el mismo mensaje en mayúsculas.
 * Demuestra manejo concurrente con ExecutorService y contadores atómicos.
 *
 * USO:
 *   javac EchoServer.java
 *   java EchoServer
 *   java EchoServer 9090
 *
 * PROBAR CON TELNET:
 *   telnet localhost 8080
 */
public class EchoServer {

    private static final int DEFAULT_PORT = 8080;

    /** Contador thread-safe de conexiones totales recibidas */
    private static final AtomicInteger totalConnections = new AtomicInteger(0);

    /** Contador thread-safe de conexiones activas en este momento */
    private static final AtomicInteger activeConnections = new AtomicInteger(0);

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;

        // Pool de hilos fijo — limita concurrencia máxima
        ExecutorService pool = Executors.newFixedThreadPool(10);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("=== Servidor Eco iniciado en puerto " + port + " ===");
            System.out.println("Máximo 10 conexiones concurrentes.\n");

            while (true) {
                Socket client = serverSocket.accept();
                int id = totalConnections.incrementAndGet();
                activeConnections.incrementAndGet();
                System.out.printf("Cliente #%d conectado desde %s | Activos: %d%n",
                        id, client.getInetAddress(), activeConnections.get());

                pool.execute(new EchoHandler(client, id));
            }
        } finally {
            pool.shutdown();
        }
    }

    /**
     * Maneja un cliente: recibe mensajes y responde con el eco en mayúsculas.
     */
    static class EchoHandler implements Runnable {

        private final Socket socket;
        private final int    clientId;

        public EchoHandler(Socket socket, int clientId) {
            this.socket   = socket;
            this.clientId = clientId;
        }

        @Override
        public void run() {
            try (
                BufferedReader in  = new BufferedReader(
                                         new InputStreamReader(socket.getInputStream()));
                PrintWriter    out = new PrintWriter(socket.getOutputStream(), true)
            ) {
                out.println("[ECO-SERVER] Conectado. Escribe mensajes (escribe 'salir' para terminar).");

                String line;
                while ((line = in.readLine()) != null) {
                    if ("salir".equalsIgnoreCase(line.trim())) {
                        out.println("[ECO-SERVER] Hasta luego!");
                        break;
                    }
                    String response = "[ECO] " + line.toUpperCase();
                    out.println(response);
                    System.out.printf("Cliente #%d → '%s' | Respuesta: '%s'%n",
                            clientId, line, response);
                }

            } catch (IOException e) {
                System.out.println("Error con cliente #" + clientId + ": " + e.getMessage());
            } finally {
                activeConnections.decrementAndGet();
                System.out.printf("Cliente #%d desconectado | Activos: %d%n",
                        clientId, activeConnections.get());
                try { socket.close(); } catch (IOException ignored) {}
            }
        }
    }
}