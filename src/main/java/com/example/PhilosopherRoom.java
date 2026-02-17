package com.example;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Philosopher (Variant 1):
 * - one counting semaphore "room" limits number of philosophers who may try to pick forks.
 * - forks are monitors (ForkMonitor).
 */
public final class PhilosopherRoom implements Runnable {
    private final int id;
    private final ForkMonitor left;
    private final ForkMonitor right;
    private final CustomSemaphore room;

    private final int iterations;

    public PhilosopherRoom(int id,
                           ForkMonitor left,
                           ForkMonitor right,
                           CustomSemaphore room,
                           int iterations) {
        this.id = id;
        this.left = left;
        this.right = right;
        this.room = room;
        this.iterations = iterations;
    }

    @Override
    public void run() {
        try {
            for (int i = 1; i <= iterations; i++) {
                think();

                Logger.log(id, "wants to eat (iteration " + i + ")");
                room.acquire();
                Logger.log(id, "entered room (room permits left=" + room.availablePermits() + ")");

                // Naive order: left then right.
                // Deadlock is prevented by room = N-1.
                left.pickUp();
                Logger.log(id, "picked LEFT fork " + left.id());

                right.pickUp();
                Logger.log(id, "picked RIGHT fork " + right.id());

                eat();

                right.putDown();
                Logger.log(id, "put down RIGHT fork " + right.id());

                left.putDown();
                Logger.log(id, "put down LEFT fork " + left.id());

                room.release();
                Logger.log(id, "left room (room permits left=" + room.availablePermits() + ")");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Logger.log(id, "interrupted");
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
