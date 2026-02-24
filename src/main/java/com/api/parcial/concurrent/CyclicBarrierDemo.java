package com.api.parcial.concurrent;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;

/**
 * TEMA DEL PDF (slides 15-16): CyclicBarrier con múltiples fases.
 *
 * Simula 4 workers que deben sincronizarse en 3 fases de procesamiento.
 * Nadie avanza a la siguiente fase hasta que TODOS terminen la actual.
 *
 * Caso de uso típico: procesamiento paralelo por etapas
 * (ej: cargar datos → procesar → guardar resultados)
 *
 * CORRER:
 *   javac CyclicBarrierDemo.java
 *   java CyclicBarrierDemo
 */
public class CyclicBarrierDemo {

    public static void main(String[] args) throws InterruptedException {
        final int NUM_WORKERS = 4;
        final String[] FASES  = {"Cargar datos", "Procesar", "Guardar resultados"};

        // Acción que se ejecuta cuando TODOS los hilos llegan a la barrera
        Runnable accionBarrera = () ->
            System.out.println("\n>>> TODOS llegaron a la barrera — avanzando a la siguiente fase <<<\n");

        CyclicBarrier barrier = new CyclicBarrier(NUM_WORKERS, accionBarrera);

        System.out.println("=== CyclicBarrier Demo — " + NUM_WORKERS + " workers, " + FASES.length + " fases ===\n");

        for (int i = 1; i <= NUM_WORKERS; i++) {
            new Thread(new Worker(barrier, i, FASES), "Worker-" + i).start();
        }
    }

    /**
     * Worker que ejecuta 3 fases y espera en la barrera al final de cada una.
     */
    static class Worker implements Runnable {
        private final CyclicBarrier barrier;
        private final int id;
        private final String[] fases;

        public Worker(CyclicBarrier barrier, int id, String[] fases) {
            this.barrier = barrier;
            this.id      = id;
            this.fases   = fases;
        }

        @Override
        public void run() {
            try {
                for (int f = 0; f < fases.length; f++) {
                    // Simular trabajo (tiempo variable por worker)
                    long trabajo = (long)(Math.random() * 1000 + 500);
                    System.out.printf("Worker-%d iniciando fase %d [%s]%n", id, f+1, fases[f]);
                    Thread.sleep(trabajo);
                    System.out.printf("Worker-%d terminó fase %d [%s] en %dms%n", id, f+1, fases[f], trabajo);

                    // Esperar a que TODOS terminen esta fase
                    barrier.await();
                }
                System.out.printf("Worker-%d completó todas las fases.%n", id);

            } catch (InterruptedException | BrokenBarrierException e) {
                System.err.println("Worker-" + id + " interrumpido: " + e.getMessage());
            }
        }
    }
}