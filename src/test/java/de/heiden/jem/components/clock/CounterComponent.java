package de.heiden.jem.components.clock;

import org.serialthreads.Interruptible;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static java.lang.Thread.interrupted;

/**
 * Counter for clock tests.
 */
public final class CounterComponent implements ClockedComponent {
    /**
     * Tick.
     */
    @SuppressWarnings("NullAway.Init")
    private Tick tick;

    /**
     * Count.
     */
    private final AtomicInteger count = new AtomicInteger();

    @Override
    public String getName() {
        return "Test counter";
    }

    @Override
    public void setTick(Tick tick) {
        this.tick = tick;
    }

    @Override
    @Interruptible
    public void run() {
        while (!interrupted()) {
            if (count.incrementAndGet() % 10 == 0) {
                System.out.print(".");
            }
            tick.waitForTick();
        }
    }

    /**
     * Count.
     */
    public int getCount() {
        return count.get();
    }

    @Override
    public String toString() {
        return count.toString();
    }
}
