package com.api.parcial.sockets;

import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * Cliente de chat que se conecta al ChatServer usando Sockets puros de Java.
 *
 * ARQUITECTURA:
 * - Hilo principal: lee mensajes del usuario (teclado) y los envía al servidor
 * - Hilo separado (MessageReceiver): escucha mensajes entrantes del servidor
 *   y los imprime en consola sin interrumpir la escritura del usuario
 *
 * USO:
 *   javac ChatClient.java
 *   java ChatClient
 *   java ChatClient localhost 9090   <- host y puerto personalizados
 */
public class ChatClient {

    private static final String DEFAULT_HOST = "localhost";
    private static final int    DEFAULT_PORT = 8080;

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : DEFAULT_HOST;
        int    port = args.length > 1 ? Integer.parseInt(args[1]) : DEFAULT_PORT;

        System.out.println("Conectando a " + host + ":" + port + "...");

        try (Socket socket = new Socket(host, port)) {
            System.out.println("Conectado al servidor.\n");

            PrintWriter  out     = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in    = new BufferedReader(
                                        new InputStreamReader(socket.getInputStream()));

            // Hilo separado para recibir mensajes del servidor
            // (no bloquea la lectura del teclado)
            Thread receiver = new Thread(new MessageReceiver(in));
            receiver.setDaemon(true); // se cierra automáticamente cuando termine main
            receiver.start();

            // Hilo principal: leer del teclado y enviar al servidor
            Scanner scanner = new Scanner(System.in);
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                out.println(line);
                if ("salir".equalsIgnoreCase(line.trim())) {
                    break;
                }
            }

        } catch (ConnectException e) {
            System.err.println("No se pudo conectar al servidor en " + host + ":" + port);
            System.err.println("Verifica que el servidor esté corriendo.");
        } catch (IOException e) {
            System.err.println("Error de conexión: " + e.getMessage());
        }

        System.out.println("Desconectado del servidor.");
    }

    // =========================================================================
    // MessageReceiver — hilo dedicado para recibir mensajes
    // =========================================================================

    /**
     * Recibe mensajes del servidor y los imprime en consola.
     * Corre en su propio hilo para no bloquear el hilo principal.
     */
    static class MessageReceiver implements Runnable {

        private final BufferedReader in;

        /**
         * @param in Stream de entrada del socket del servidor
         */
        public MessageReceiver(BufferedReader in) {
            this.in = in;
        }

        @Override
        public void run() {
            try {
                String message;
                while ((message = in.readLine()) != null) {
                    System.out.println(message);
                }
            } catch (IOException e) {
                System.out.println("\nConexión con el servidor cerrada.");
            }
        }
    }
}