package com.api.parcial.concurrent;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * TEMAS DEL PDF (slides 14, 17, 18): Sincronización, seguros y Deadlock.
 *
 * Contiene 3 ejemplos:
 *  1. Contador con método sincronizado (problema sin sync → race condition)
 *  2. Bloques sincronizados con locks separados (slide 17 - mejora concurrencia)
 *  3. Demostración y solución de Deadlock (slide 18)
 *
 * CORRER:
 *   javac SincronizacionDemo.java
 *   java SincronizacionDemo
 */
public class SincronizacionDemo {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("===== 1. CONTADOR CON synchronized =====");
        demoContadorSincronizado();

        System.out.println("\n===== 2. LOCKS SEPARADOS (slide 17) =====");
        demoLocksSeparados();

        System.out.println("\n===== 3. DEADLOCK RESUELTO (slide 18) =====");
        demoDeadlockResuelto();
    }

    // =========================================================================
    // 1. Contador sincronizado vs no sincronizado
    // =========================================================================

    static void demoContadorSincronizado() throws InterruptedException {
        ContadorSincronizado contador = new ContadorSincronizado();

        // 10 hilos incrementan 1000 veces cada uno → debe dar exactamente 10000
        Thread[] hilos = new Thread[10];
        for (int i = 0; i < 10; i++) {
            hilos[i] = new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    contador.incrementar();
                }
            });
            hilos[i].start();
        }
        for (Thread h : hilos) h.join();

        System.out.println("Esperado: 10000 | Obtenido: " + contador.getValor());
        System.out.println(contador.getValor() == 10000
            ? "✓ Correcto — synchronized garantizó consistencia"
            : "✗ Error de race condition (no debería pasar con synchronized)");
    }

    /**
     * Contador thread-safe con método sincronizado (slide 14).
     * Un solo hilo puede ejecutar incrementar() a la vez.
     */
    static class ContadorSincronizado {
        private int valor = 0;

        /** synchronized = solo un hilo entra a la vez */
        public synchronized void incrementar() {
            valor++;
        }

        public synchronized int getValor() {
            return valor;
        }
    }

    // =========================================================================
    // 2. Locks separados para mejorar concurrencia (slide 17)
    // =========================================================================

    static void demoLocksSeparados() throws InterruptedException {
        SynchronizedStatement obj = new SynchronizedStatement();

        // c1 y c2 se pueden incrementar en paralelo porque usan locks distintos
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 5; i++) {
                obj.inc1();
                try { Thread.sleep(50); } catch (InterruptedException e) {}
            }
        }, "Hilo-C1");

        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 5; i++) {
                obj.inc2();
                try { Thread.sleep(50); } catch (InterruptedException e) {}
            }
        }, "Hilo-C2");

        t1.start(); t2.start();
        t1.join();  t2.join();

        System.out.println("c1=" + obj.getC1() + " c2=" + obj.getC2()
            + " (ambos incrementados en paralelo sin interferencia)");
    }

    /**
     * Exactamente el ejemplo del PDF slide 17:
     * Dos contadores independientes con locks separados.
     * Mejora la concurrencia vs tener un solo lock de objeto.
     */
    static class SynchronizedStatement {
        private long c1 = 0;
        private long c2 = 0;
        private final Object lock1 = new Object();
        private final Object lock2 = new Object();

        public void inc1() {
            synchronized (lock1) { c1++; }
            System.out.println(Thread.currentThread().getName() + " → c1=" + c1);
        }

        public void inc2() {
            synchronized (lock2) { c2++; }
            System.out.println(Thread.currentThread().getName() + " → c2=" + c2);
        }

        public long getC1() { return c1; }
        public long getC2() { return c2; }
    }

    // =========================================================================
    // 3. Deadlock y su solución (slide 18)
    // =========================================================================

    static void demoDeadlockResuelto() throws InterruptedException {
        // PROBLEMA (slide 18): alphonse.bow(gaston) y gaston.bow(alphonse)
        // crean deadlock porque cada uno espera el lock del otro.
        //
        // SOLUCIÓN: adquirir siempre los locks en el mismo orden usando
        // ReentrantLock con tryLock(), o usando un orden fijo por ID.

        FriendSafe alphonse = new FriendSafe("Alphonse", 1);
        FriendSafe gaston   = new FriendSafe("Gaston",   2);

        Thread t1 = new Thread(() -> alphonse.bow(gaston), "Hilo-Alphonse");
        Thread t2 = new Thread(() -> gaston.bow(alphonse), "Hilo-Gaston");

        t1.start(); t2.start();
        t1.join();  t2.join();

        System.out.println("✓ Sin deadlock — locks adquiridos en orden fijo por ID");
    }

    /**
     * Versión segura de Friend del PDF slide 18.
     * Evita deadlock adquiriendo siempre el lock de menor ID primero.
     */
    static class FriendSafe {
        private final String name;
        private final int id;
        private final Lock lock = new ReentrantLock();

        public FriendSafe(String name, int id) {
            this.name = name;
            this.id   = id;
        }

        public String getName() { return name; }

        /**
         * Hace la reverencia. Para evitar deadlock, siempre adquiere
         * primero el lock del objeto con menor ID.
         */
        public void bow(FriendSafe bower) {
            FriendSafe primero  = this.id < bower.id ? this : bower;
            FriendSafe segundo  = this.id < bower.id ? bower : this;

            primero.lock.lock();
            try {
                segundo.lock.lock();
                try {
                    System.out.printf("%s: %s me hizo una reverencia!%n", name, bower.name);
                    bowBack(bower);
                } finally {
                    segundo.lock.unlock();
                }
            } finally {
                primero.lock.unlock();
            }
        }

        private void bowBack(FriendSafe bower) {
            System.out.printf("%s: Le hice una reverencia de vuelta a %s!%n", name, bower.name);
        }
    }
}