package com.api.parcial.concurrent;

import java.util.LinkedList;
import java.util.Queue;

/**
 * EJERCICIO DEL PDF (slide 21): Producer-Consumer con cola sincrónica.
 *
 * - Producer pone 10 elementos en la cola
 * - Consumer saca 10 elementos de la cola
 * - 1 solo espacio de memoria (capacidad = 1)
 * - Usa wait() y notifyAll() para sincronizar (slide 20)
 *
 * CORRER:
 *   javac ProducerConsumer.java
 *   java ProducerConsumer
 */
public class ProducerConsumer {

    public static void main(String[] args) throws InterruptedException {
        ColaSincronica cola = new ColaSincronica(1); // 1 solo espacio

        Thread producer = new Thread(new Producer(cola, 10), "Producer");
        Thread consumer = new Thread(new Consumer(cola, 10), "Consumer");

        producer.start();
        consumer.start();

        producer.join();
        consumer.join();

        System.out.println("\n=== Fin: Producer y Consumer terminaron ===");
    }

    // =========================================================================
    // Cola sincrónica con capacidad limitada
    // =========================================================================

    /**
     * Cola thread-safe con capacidad fija.
     * Usa wait/notifyAll para bloquear cuando está llena o vacía.
     */
    static class ColaSincronica {
        private final Queue<Integer> queue = new LinkedList<>();
        private final int capacidad;

        public ColaSincronica(int capacidad) {
            this.capacidad = capacidad;
        }

        /**
         * Pone un elemento. Bloquea si la cola está llena.
         */
        public synchronized void put(int item) throws InterruptedException {
            // Esperar mientras la cola esté llena (bloque con guarda - slide 19)
            while (queue.size() == capacidad) {
                System.out.println("[Producer] Cola llena, esperando...");
                wait(); // libera el seguro y espera
            }
            queue.add(item);
            System.out.printf("[Producer] Produjo: %d | Cola: %s%n", item, queue);
            notifyAll(); // notifica al consumer que hay elemento disponible
        }

        /**
         * Saca un elemento. Bloquea si la cola está vacía.
         */
        public synchronized int take() throws InterruptedException {
            // Esperar mientras la cola esté vacía
            while (queue.isEmpty()) {
                System.out.println("[Consumer] Cola vacía, esperando...");
                wait();
            }
            int item = queue.poll();
            System.out.printf("[Consumer] Consumió: %d | Cola: %s%n", item, queue);
            notifyAll(); // notifica al producer que hay espacio
            return item;
        }
    }

    // =========================================================================
    // Producer
    // =========================================================================

    static class Producer implements Runnable {
        private final ColaSincronica cola;
        private final int cantidad;

        public Producer(ColaSincronica cola, int cantidad) {
            this.cola     = cola;
            this.cantidad = cantidad;
        }

        @Override
        public void run() {
            try {
                for (int i = 1; i <= cantidad; i++) {
                    cola.put(i);
                    Thread.sleep(100); // simula tiempo de producción
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // =========================================================================
    // Consumer
    // =========================================================================

    static class Consumer implements Runnable {
        private final ColaSincronica cola;
        private final int cantidad;

        public Consumer(ColaSincronica cola, int cantidad) {
            this.cola     = cola;
            this.cantidad = cantidad;
        }

        @Override
        public void run() {
            try {
                for (int i = 0; i < cantidad; i++) {
                    int item = cola.take();
                    Thread.sleep(200); // consumer más lento que producer
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}