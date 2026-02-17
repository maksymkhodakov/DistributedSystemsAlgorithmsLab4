package com.example;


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

    public synchronized void acquire() throws InterruptedException {
        while (permits == 0) {
            wait();
        }
        permits--;
    }

    public synchronized boolean tryAcquire() {
        if (permits > 0) {
            permits--;
            return true;
        }
        return false;
    }

    public synchronized void release() {
        permits++;
        notifyAll();
    }

    public synchronized int availablePermits() {
        return permits;
    }
}
