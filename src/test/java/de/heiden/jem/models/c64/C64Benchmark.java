package de.heiden.jem.models.c64;

import de.heiden.jem.components.clock.serialthreads.SerialClock;
import de.heiden.jem.models.c64.components.C64;
import org.serialthreads.agent.TransformingClassLoader;
import org.serialthreads.transformer.Strategies;

import java.util.concurrent.TimeUnit;

import static java.lang.Thread.currentThread;

/**
 * Benchmark for the speed of the C64 with the serial clock.
 * The C64 boots and idles at the BASIC prompt, the ticks per second are measured.
 * Used to compare the strategies of the serial threads,
 * the strategy is selected via the system property "serialthreads.strategy".
 */
public final class C64Benchmark {
    /**
     * Number of ticks per run of the clock.
     */
    private static final int TICKS = 1_000_000;

    /**
     * Duration of the warm-up in nanoseconds.
     */
    private static final long WARM_UP = TimeUnit.SECONDS.toNanos(Integer.getInteger("warmUp", 5));

    /**
     * Duration of each measurement in nanoseconds.
     */
    private static final long MEASUREMENT = TimeUnit.SECONDS.toNanos(Integer.getInteger("measurement", 5));

    /**
     * Number of measurements.
     */
    private static final int MEASUREMENTS = Integer.getInteger("measurements", 3);

    /**
     * Start the benchmark.
     */
    public static void main(String[] args) throws Exception {
        // Execute the benchmark with byte code transformation.
        var classLoader = C64Benchmark.class.getClassLoader();
        var transformingClassLoader = new TransformingClassLoader(classLoader, Strategies.DEFAULT, "de.heiden.jem");
        currentThread().setContextClassLoader(transformingClassLoader);
        transformingClassLoader.loadClass(C64Benchmark.class.getName()).getMethod("benchmark").invoke(null);
    }

    /**
     * Benchmark the C64.
     * Public, because it is called via reflection.
     */
    public static void benchmark() throws Exception {
        try (var clock = new SerialClock()) {
            C64.builder(clock).realTime(false).build();

            for (var end = System.nanoTime() + WARM_UP; System.nanoTime() < end; ) {
                clock.run(TICKS);
            }

            var strategy = System.getProperty(Strategies.DEFAULT_PROPERTY, "default");
            for (var i = 0; i < MEASUREMENTS; i++) {
                var ticks = 0L;
                var start = System.nanoTime();
                long elapsed;
                do {
                    clock.run(TICKS);
                    ticks += TICKS;
                    elapsed = System.nanoTime() - start;
                } while (elapsed < MEASUREMENT);

                System.out.printf("%-10s %6.1f ns/tick  %6.2f million ticks/s%n",
                        strategy, (double) elapsed / ticks, ticks * 1e3 / elapsed);
            }
        }
    }
}
