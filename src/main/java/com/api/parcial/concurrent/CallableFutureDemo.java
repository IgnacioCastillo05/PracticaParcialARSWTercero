package com.api.parcial.concurrent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * TEMAS DEL PDF (slides 23-28): Concurrencia de alto nivel.
 * Callable, Future, ExecutorService, Pool de hilos.
 *
 * Simula un sistema que procesa N tareas en paralelo y espera los resultados.
 * Cada tarea hace un "cálculo pesado" (simulado con sleep) y retorna un valor.
 *
 * CORRER:
 *   javac CallableFutureDemo.java
 *   java CallableFutureDemo
 */
public class CallableFutureDemo {

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        System.out.println("===== Callable + Future + Pool de Hilos =====\n");

        final int NUM_TAREAS = 8;
        final int POOL_SIZE  = 3; // solo 3 hilos para 8 tareas → pool reutiliza

        // Pool de tamaño fijo (slide 26: newFixedThreadPool)
        ExecutorService executor = Executors.newFixedThreadPool(POOL_SIZE);

        System.out.printf("Pool: %d hilos | Tareas: %d%n%n", POOL_SIZE, NUM_TAREAS);

        // Enviar todas las tareas y guardar los Futures
        List<Future<String>> futures = new ArrayList<>();
        long inicio = System.currentTimeMillis();

        for (int i = 1; i <= NUM_TAREAS; i++) {
            final int tareaId = i;

            // Callable retorna un valor (a diferencia de Runnable que es void)
            Callable<String> tarea = () -> {
                String hilo = Thread.currentThread().getName();
                long duracion = (long)(Math.random() * 800 + 200);

                System.out.printf("  [%s] Tarea-%d iniciada (durará %dms)%n",
                        hilo, tareaId, duracion);
                Thread.sleep(duracion);

                String resultado = String.format("Resultado-%d (procesado por %s en %dms)",
                        tareaId, hilo, duracion);
                System.out.printf("  [%s] Tarea-%d completada%n", hilo, tareaId);
                return resultado;
            };

            futures.add(executor.submit(tarea));
        }

        // Recolectar resultados — future.get() bloquea hasta que esté listo
        System.out.println("\n--- Recolectando resultados ---");
        for (int i = 0; i < futures.size(); i++) {
            String resultado = futures.get(i).get(); // espera si no terminó
            System.out.println("✓ " + resultado);
        }

        long total = System.currentTimeMillis() - inicio;

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        System.out.printf("%n=== Fin: %d tareas procesadas en %dms con pool de %d hilos ===%n",
                NUM_TAREAS, total, POOL_SIZE);
        System.out.println("(Secuencial habría tardado ~" + (NUM_TAREAS * 500) + "ms estimado)");
    }
}