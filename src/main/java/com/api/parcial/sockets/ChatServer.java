package com.api.parcial.sockets;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * Servidor de chat multiusuario usando Sockets puros de Java.
 *
 * ARQUITECTURA:
 * - Un hilo principal acepta conexiones entrantes (ServerSocket)
 * - Por cada cliente que se conecta, se crea un hilo dedicado (ClientHandler)
 * - Los mensajes se difunden (broadcast) a todos los clientes conectados
 *
 * USO:
 *   javac ChatServer.java
 *   java ChatServer
 *   java ChatServer 9090   <- puerto personalizado
 */
public class ChatServer {

    private static final int DEFAULT_PORT = 8080;

    /** Lista thread-safe de todos los clientes conectados */
    private static final List<ClientHandler> clients =
            Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;

        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("=== Servidor de Chat iniciado en puerto " + port + " ===");
        System.out.println("Esperando conexiones...\n");

        // ExecutorService para manejar múltiples clientes concurrentemente
        ExecutorService pool = Executors.newCachedThreadPool();

        try {
            while (true) {
                // Bloquea hasta que un cliente se conecte
                Socket clientSocket = serverSocket.accept();
                System.out.println("Nueva conexión desde: " + clientSocket.getInetAddress());

                // Crear handler para este cliente y ejecutarlo en un hilo separado
                ClientHandler handler = new ClientHandler(clientSocket);
                clients.add(handler);
                pool.execute(handler);
            }
        } finally {
            serverSocket.close();
            pool.shutdown();
        }
    }

    /**
     * Envía un mensaje a todos los clientes conectados excepto al emisor.
     *
     * @param message  Mensaje a difundir
     * @param sender   Cliente que envió el mensaje (se excluye del broadcast)
     */
    public static void broadcast(String message, ClientHandler sender) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client != sender) {
                    client.sendMessage(message);
                }
            }
        }
        System.out.println("[BROADCAST] " + message);
    }

    /**
     * Elimina un cliente de la lista cuando se desconecta.
     *
     * @param handler Cliente a eliminar
     */
    public static void removeClient(ClientHandler handler) {
        clients.remove(handler);
        System.out.println("Cliente desconectado. Clientes activos: " + clients.size());
    }

    // =========================================================================
    // ClientHandler — hilo dedicado por cliente
    // =========================================================================

    /**
     * Maneja la comunicación con un cliente específico.
     * Se ejecuta en su propio hilo para no bloquear al servidor.
     */
    static class ClientHandler implements Runnable {

        private final Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String username;

        /**
         * @param socket Socket del cliente conectado
         */
        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                // Configurar streams de entrada/salida
                out = new PrintWriter(socket.getOutputStream(), true);
                in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                // Pedir nombre de usuario
                out.println("Ingresa tu nombre de usuario:");
                username = in.readLine();

                if (username == null || username.isBlank()) {
                    username = "Anónimo-" + socket.getPort();
                }

                System.out.println(username + " se unió al chat.");
                broadcast("[SERVIDOR] " + username + " se unió al chat.", this);
                out.println("[SERVIDOR] Bienvenido al chat, " + username + "!");
                out.println("[SERVIDOR] Escribe 'salir' para desconectarte.\n");

                // Escuchar mensajes del cliente
                String message;
                while ((message = in.readLine()) != null) {
                    if ("salir".equalsIgnoreCase(message.trim())) {
                        break;
                    }
                    String formatted = "[" + username + "]: " + message;
                    broadcast(formatted, this);
                }

            } catch (IOException e) {
                System.out.println("Error con cliente " + username + ": " + e.getMessage());
            } finally {
                disconnect();
            }
        }

        /**
         * Envía un mensaje a este cliente.
         *
         * @param message Mensaje a enviar
         */
        public void sendMessage(String message) {
            if (out != null) {
                out.println(message);
            }
        }

        /**
         * Cierra la conexión y notifica al servidor.
         */
        private void disconnect() {
            try {
                if (username != null) {
                    broadcast("[SERVIDOR] " + username + " salió del chat.", this);
                    System.out.println(username + " se desconectó.");
                }
                removeClient(this);
                socket.close();
            } catch (IOException e) {
                System.out.println("Error al cerrar socket: " + e.getMessage());
            }
        }
    }
}