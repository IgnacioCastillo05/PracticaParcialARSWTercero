package com.api.parcial.concurrent;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * TEMA DEL PDF (slide 22): Objetos inmutables como estrategia thread-safe.
 *
 * Demuestra que objetos inmutables NO necesitan sincronización porque
 * su estado nunca cambia después de crearse.
 *
 * Reglas del PDF:
 *  - No hay setters
 *  - Todos los campos son final y private
 *  - Clase final (no se puede extender)
 *  - No se comparten referencias a objetos mutables internos
 *
 * CORRER:
 *   javac ObjetosInmutablesDemo.java
 *   java ObjetosInmutablesDemo
 */
public class ObjetosInmutablesDemo {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("===== Objetos Inmutables (slide 22) =====\n");

        // Crear punto inmutable — compartido entre hilos sin sincronización
        final PuntoInmutable punto = new PuntoInmutable(3.0, 4.0);
        final TransaccionInmutable tx = new TransaccionInmutable(1001, "COMPRA", 250.75);

        System.out.println("Punto creado: " + punto);
        System.out.println("Transacción creada: " + tx);
        System.out.println("\nAccediendo desde 10 hilos en paralelo:\n");

        // 10 hilos leen el mismo objeto inmutable — NUNCA hay race condition
        ExecutorService executor = Executors.newFixedThreadPool(10);

        for (int i = 1; i <= 10; i++) {
            final int hiloId = i;
            executor.execute(() -> {
                // Leer sin sincronización — seguro porque el objeto es inmutable
                double distancia = punto.distanciaAlOrigen();
                String resumen   = tx.getResumen();
                System.out.printf("  Hilo-%d → distancia=%.2f | tx=%s%n",
                        hiloId, distancia, resumen);
            });
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        // Demostrar "operaciones" que devuelven nuevos objetos en lugar de mutar
        PuntoInmutable puntoMovido = punto.mover(1.0, 2.0);
        System.out.println("\nOriginal: " + punto);
        System.out.println("Movido:   " + puntoMovido);
        System.out.println("(Son objetos diferentes — el original no cambió)");
    }

    // =========================================================================
    // Objeto inmutable: PuntoInmutable
    // =========================================================================

    /**
     * Punto 2D completamente inmutable.
     * Cumple todas las reglas del PDF slide 22.
     */
    static final class PuntoInmutable {
        private final double x;
        private final double y;

        public PuntoInmutable(double x, double y) {
            this.x = x;
            this.y = y;
        }

        public double getX() { return x; }
        public double getY() { return y; }

        /** Cálculo derivado — no muta el estado */
        public double distanciaAlOrigen() {
            return Math.sqrt(x * x + y * y);
        }

        /**
         * "Modificar" devuelve un NUEVO objeto, no muta este.
         * Así se trabaja con objetos inmutables.
         */
        public PuntoInmutable mover(double dx, double dy) {
            return new PuntoInmutable(x + dx, y + dy);
        }

        @Override
        public String toString() {
            return String.format("Punto(%.1f, %.1f)", x, y);
        }
    }

    // =========================================================================
    // Objeto inmutable: TransaccionInmutable
    // =========================================================================

    /**
     * Transacción financiera inmutable.
     * Una vez creada, sus datos nunca cambian.
     */
    static final class TransaccionInmutable {
        private final int    id;
        private final String tipo;
        private final double monto;

        public TransaccionInmutable(int id, String tipo, double monto) {
            if (monto < 0) throw new IllegalArgumentException("Monto no puede ser negativo");
            this.id    = id;
            this.tipo  = tipo;
            this.monto = monto;
        }

        public int    getId()    { return id; }
        public String getTipo()  { return tipo; }
        public double getMonto() { return monto; }

        public String getResumen() {
            return String.format("TX#%d [%s] $%.2f", id, tipo, monto);
        }

        @Override
        public String toString() { return getResumen(); }
    }
}