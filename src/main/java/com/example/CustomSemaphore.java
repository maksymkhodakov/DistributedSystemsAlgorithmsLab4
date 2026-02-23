package com.example;

import java.util.function.IntConsumer;

/**
 * Custom semaphore implemented using synchronized + wait/notify.
 * Features:
 * - acquire() blocking
 * - tryAcquire() non-blocking
 * - release()
 */
public final class CustomSemaphore {
    private int permits;

    public CustomSemaphore(final int initialPermits) {
        if (initialPermits < 0) {
            throw new IllegalArgumentException("permits must be >= 0");
        }
        this.permits = initialPermits;
    }

    public synchronized int acquire() throws InterruptedException {
        while (permits == 0) {
            wait();
        }
        return --permits;
    }

    /** Acquires a permit and invokes {@code onAcquired} with the remaining permit count
     *  atomically inside the synchronized block, before any other thread can observe the change. */
    public synchronized void acquire(IntConsumer onAcquired) throws InterruptedException {
        while (permits == 0) {
            wait();
        }
        --permits;
        onAcquired.accept(permits);
    }

    public synchronized boolean tryAcquire() {
        if (permits > 0) {
            permits--;
            return true;
        }
        return false;
    }

    public synchronized int release() {
        int p = ++permits;
        notifyAll();
        return p;
    }

    /** Increments permits, invokes {@code onReleased} with the new permit count atomically
     *  inside the synchronized block (before notifyAll), then wakes waiters. */
    public synchronized void release(IntConsumer onReleased) {
        ++permits;
        onReleased.accept(permits);
        notifyAll();
    }
}
