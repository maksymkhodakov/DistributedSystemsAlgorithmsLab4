package com.example;

/**
 * Fork represented as a binary semaphore (1 permit).
 * Uses CustomSemaphore under the hood.
 */
public final class ForkSemaphore {
    private final int id;
    private final CustomSemaphore sem = new CustomSemaphore(1);

    public ForkSemaphore(int id) {
        this.id = id;
    }

    public int id() {
        return id;
    }

    public boolean tryAcquire() {
        return sem.tryAcquire();
    }

    public void release() {
        sem.release();
    }
}
