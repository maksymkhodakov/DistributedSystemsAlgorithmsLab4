package com.example;

/**
 * Fork implemented as a monitor
 * One philosopher can hold it at a time.
 * We use synchronized + wait/notify for exclusive ownership.
 */
public final class ForkMonitor {
    private final int id;
    private boolean taken = false;

    public ForkMonitor(int id) {
        this.id = id;
    }

    public int id() {
        return id;
    }

    public synchronized void pickUp() throws InterruptedException {
        while (taken) {
            wait();
        }
        taken = true;
    }

    public synchronized void putDown() {
        taken = false;
        notifyAll();
    }
}
