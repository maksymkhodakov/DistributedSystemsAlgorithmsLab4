package com.example;

import java.util.ArrayList;
import java.util.List;

/**
 * Runs both required solutions for N=5:
 * 1) One counting semaphore (room = N-1) + fork monitors
 * 2) Mutex + five fork semaphores
 */
public class App {

    private static final int N = 5;
    private static final int ITERATIONS = 10;

    public static void main(String[] args) throws Exception {
        Logger.info("=== Variant 1: N=5, ONE counting semaphore (room=N-1) ===");
        runVariant1();

        Thread.sleep(400);

        Logger.info("\n=== Variant 2: N=5, mutex + five fork semaphores (custom) ===");
        runVariant2();
    }

    private static void runVariant1() throws InterruptedException {
        final CustomSemaphore room = new CustomSemaphore(N - 1);

        final ForkMonitor[] forks = new ForkMonitor[N];
        for (int i = 0; i < N; i++) {
            forks[i] = new ForkMonitor(i);
        }

        final List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < N; i++) {
            final ForkMonitor left = forks[i];
            final ForkMonitor right = forks[(i + 1) % N];
            final Thread t = new Thread(new PhilosopherRoom(i, left, right, room, ITERATIONS), "P" + i);
            threads.add(t);
            t.start();
        }

        for (final Thread t : threads) {
            t.join();
        }
        Logger.info("Variant 1 finished");
    }

    private static void runVariant2() throws InterruptedException {
        final CustomSemaphore mutex = new CustomSemaphore(1);

        final ForkSemaphore[] forks = new ForkSemaphore[N];
        for (int i = 0; i < N; i++){
            forks[i] = new ForkSemaphore(i);
        }

        final List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < N; i++) {
            final ForkSemaphore left = forks[i];
            final ForkSemaphore right = forks[(i + 1) % N];
            final Thread t = new Thread(new PhilosopherMutexForks(i, left, right, mutex, ITERATIONS), "P" + i);
            threads.add(t);
            t.start();
        }

        for (final Thread t : threads) {
            t.join();
        }
        Logger.info("Variant 2 finished");
    }
}
