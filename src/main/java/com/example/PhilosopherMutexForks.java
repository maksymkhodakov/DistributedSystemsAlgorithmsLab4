package com.example;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Philosopher (Variant 2):
 * - global mutex (CustomSemaphore(1))
 * - five fork semaphores (ForkSemaphore)
 * Strategy:
 *  - lock mutex
 *  - tryAcquire both forks
 *  - if failed: release any acquired, unlock mutex, backoff, retry
 */
public final class PhilosopherMutexForks implements Runnable {
    private final int id;
    private final ForkSemaphore left;
    private final ForkSemaphore right;
    private final CustomSemaphore mutex;
    private final int iterations;

    public PhilosopherMutexForks(int id,
                                 ForkSemaphore left,
                                 ForkSemaphore right,
                                 CustomSemaphore mutex,
                                 int iterations) {
        this.id = id;
        this.left = left;
        this.right = right;
        this.mutex = mutex;
        this.iterations = iterations;
    }

    @Override
    public void run() {
        try {
            for (int i = 1; i <= iterations; i++) {
                think();

                Logger.log(id, "wants to eat (iteration " + i + ")");

                startMainCycle();

                // We are holding both forks here, mutex already released only when failed.
                // On success, we still hold mutex! => we must release it now.
                mutex.release();

                eat();

                right.release();
                left.release();
                Logger.log(id, "put down forks " + left.id() + " and " + right.id());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Logger.log(id, "interrupted");
        }
    }

    private void startMainCycle() throws InterruptedException {
        while (true) {
            mutex.acquire();
            boolean gotLeft = false;
            boolean gotRight = false;

            try {
                gotLeft = left.tryAcquire();
                if (gotLeft) {
                    gotRight = right.tryAcquire();
                }

                if (gotLeft && gotRight) {
                    Logger.log(id, "picked LEFT fork " + left.id() + " and RIGHT fork " + right.id());
                    break; // success, keep forks
                }
            } finally {
                // If not successful: release what was acquired
                if (!(gotLeft && gotRight)) {
                    if (gotLeft) {
                        left.release();
                    }
                    mutex.release();
                }
            }

            // Backoff before retry to reduce contention/starvation
            Thread.sleep(ThreadLocalRandom.current().nextInt(5, 25));
        }
    }

    private void think() throws InterruptedException {
        Logger.log(id, "thinking...");
        Thread.sleep(ThreadLocalRandom.current().nextInt(30, 120));
    }

    private void eat() throws InterruptedException {
        Logger.log(id, "EATING");
        Thread.sleep(ThreadLocalRandom.current().nextInt(30, 120));
    }
}
