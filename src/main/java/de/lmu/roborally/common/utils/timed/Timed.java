package de.lmu.roborally.common.utils.timed;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/**
 * Utility class for measuring and logging execution time of code blocks.
 * Thread-safe and provides detailed timing information.
 */
public class Timed {
    private static final Map<Integer, Timer> instances = new ConcurrentHashMap<>();
    private static final AtomicInteger idGenerator = new AtomicInteger(0);

    /**
     * Creates and starts a new timer.
     *
     * @param cls Class to use for logging
     *
     * @return A new timer instance
     */
    public static Timer start(Class<?> cls) {
        return new Timer(cls);
    }

    /**
     * Creates and starts a new named timer.
     *
     * @param cls  Class to use for logging
     * @param name Custom name for this timer
     *
     * @return A new timer instance
     */
    public static Timer start(Class<?> cls, String name) {
        return new Timer(cls, 0, name);
    }

    /**
     * Creates and starts a new named timer.
     *
     * @param cls          Class to use for logging
     * @param name         Custom name for this timer
     * @param maxRuntimeMs Maximum runtime in milliseconds before warning
     *
     * @return A new timer instance
     */
    public static Timer start(Class<?> cls, String name, int maxRuntimeMs) {
        return new Timer(cls, maxRuntimeMs, name);
    }

    /**
     * Retrieves an active timer by ID.
     *
     * @param id Timer ID
     *
     * @return Timer instance or null if not found
     */
    public static Timer get(int id) {
        return instances.get(id);
    }

    /**
     * Times execution of the provided code block.
     *
     * @param cls   Class to use for logging
     * @param block Code to time
     */
    public static void run(Class<?> cls, Runnable block) {
        try (Timer timer = start(cls)) {
            block.run();
        }
    }

    /**
     * Times execution of the provided code block and returns its result.
     *
     * @param cls   Class to use for logging
     * @param block Code to time that returns a value
     * @param <T>   The type of the result
     *
     * @return The result from the timed block
     */
    public static <T> T runWithResult(Class<?> cls, Supplier<T> block) {
        try (Timer timer = start(cls)) {
            return block.get();
        }
    }

    /**
     * Thread-safe timer for measuring elapsed time.
     */
    public static class Timer implements AutoCloseable {
        private final long startTime;
        private final int id;
        private final List<Section> sectionPoints = new CopyOnWriteArrayList<>();
        private final Logger logger;
        private final String name;
        private Thread maxRuntimeThread;
        private volatile boolean closed = false;

        /**
         * Creates a new timer for the specified class with an optional maximum runtime.
         *
         * @param cls          Class to use for logging
         * @param maxRuntimeMs Maximum runtime in milliseconds before warning
         */
        public Timer(Class<?> cls, int maxRuntimeMs) {
            this(cls, maxRuntimeMs, null);
        }

        /**
         * Creates a new timer for the specified class with no maximum runtime.
         *
         * @param cls Class to use for logging
         */
        public Timer(Class<?> cls) {
            this(cls, 0, null);
        }

        /**
         * Creates a new timer for the specified class with an optional maximum runtime and name.
         *
         * @param cls          Class to use for logging
         * @param maxRuntimeMs Maximum runtime in milliseconds before warning
         * @param name         Custom name for this timer
         */
        public Timer(Class<?> cls, int maxRuntimeMs, String name) {
            id = idGenerator.getAndIncrement();
            instances.put(id, this);
            this.logger = LogManager.getLogger(cls);
            this.startTime = System.nanoTime();
            this.name = name;

            if (maxRuntimeMs > 0) {
                maxRuntimeThread = new Thread(() -> {
                    try {
                        Thread.sleep(maxRuntimeMs);
                        if (!closed) {
                            String timerDesc = name != null ? name + " (ID: " + id + ")" : "ID: " + id;
                            logger.warn("Timer {} exceeded max runtime of {}ms", timerDesc, maxRuntimeMs);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
                maxRuntimeThread.setDaemon(true);
                maxRuntimeThread.start();
            }
        }

        /**
         * Marks a section point without a label.
         *
         * @return this Timer instance for method chaining
         */
        public Timer section() {
            sectionPoints.add(new Section(getElapsedTime(), null));
            //logger.debug("Section {}: {}ms", sectionPoints.size(), getElapsedTimeInMs());
            return this;
        }

        /**
         * Marks a section point with a label.
         *
         * @param label Label for the section
         *
         * @return this Timer instance for method chaining
         */
        public Timer section(String label) {
            sectionPoints.add(new Section(getElapsedTime(), label));
            //logger.debug("Section {} ({}): {}ms", sectionPoints.size(), label, getElapsedTimeInMs());
            return this;
        }

        /**
         * Marks a section point with configurable logging.
         *
         * @param log Whether to log this section
         *
         * @return this Timer instance for method chaining
         */
        public Timer section(boolean log) {
            sectionPoints.add(new Section(getElapsedTime(), null));
            if (log) {
                logger.info("Section {}: {}ms", sectionPoints.size(), getElapsedTimeInMs());
            }
            return this;
        }

        /**
         * Marks a labeled section point with configurable logging.
         *
         * @param label Label for the section
         * @param log   Whether to log this section
         *
         * @return this Timer instance for method chaining
         */
        public Timer section(String label, boolean log) {
            sectionPoints.add(new Section(getElapsedTime(), label));
            if (log) {
                logger.info("Section {} ({}): {}ms", sectionPoints.size(), label, getElapsedTimeInMs());
            }
            return this;
        }

        /**
         * Gets elapsed time in nanoseconds.
         *
         * @return Elapsed time in nanoseconds
         */
        public long getElapsedTime() {
            return System.nanoTime() - startTime;
        }

        /**
         * Gets elapsed time in milliseconds.
         *
         * @return Elapsed time in milliseconds
         */
        public long getElapsedTimeInMs() {
            return getElapsedTime() / 1_000_000;
        }

        /**
         * Gets elapsed time in microseconds.
         *
         * @return Elapsed time in microseconds
         */
        public long getElapsedTimeInUs() {
            return getElapsedTime() / 1_000;
        }

        /**
         * Logs the total time.
         *
         * @return this Timer instance for method chaining
         */
        public Timer log() {
            String timerDesc = name != null ? name + " (ID: " + id + ")" : "ID: " + id;
            logger.info("Timer {}: {}ms", timerDesc, getElapsedTimeInMs());
            return this;
        }

        /**
         * Logs the total time with optional section details.
         *
         * @param sections Whether to log section details
         *
         * @return this Timer instance for method chaining
         */
        public Timer log(boolean sections) {
            if (sections) {
                long previousPoint = 0;
                for (int i = 0; i < sectionPoints.size(); i++) {
                    Section section = sectionPoints.get(i);
                    String sectionDesc = section.label != null ?
                            String.format("Section %d (%s)", i + 1, section.label) :
                            String.format("Section %d", i + 1);

                    logger.info("{}: {}ms", sectionDesc, (section.timestamp - previousPoint) / 1_000_000);
                    previousPoint = section.timestamp;
                }
            }
            log();
            return this;
        }

        /**
         * Logs with detailed statistics for loop processing.
         *
         * @param isLoop   Whether this timer is used for loop processing
         *                 This will log average section times if applicable.
         *                 If sections are enabled, it will also log section times.
         *                 If no sections are recorded, it will log the total time.
         * @param sections Whether to log section details
         *                 This will log each section's time if true.
         *
         * @return this Timer instance for method chaining
         */
        public Timer log(boolean sections, boolean isLoop) {
            log(sections);
            if (isLoop) {
                int numSections = sectionPoints.size();
                long duration = getElapsedTimeInMs();
                if (numSections > 0) {
                    long avgSectionTime = duration / numSections;
                    logger.info("Average section time: {}ms", avgSectionTime);
                } else {
                    logger.info("No sections recorded, total time: {}ms", duration);
                }
            }
            return this;
        }

        /**
         * Logs timing with microsecond precision.
         *
         * @return this Timer instance for method chaining
         */
        public Timer logHighPrecision() {
            String timerDesc = name != null ? name + " (ID: " + id + ")" : "ID: " + id;
            logger.info("Timer {} (high precision): {}μs", timerDesc, getElapsedTimeInUs());
            return this;
        }

        /**
         * Closes the timer, logging the total elapsed time.
         */
        @Override
        public void close() {
            try {
                closed = true;
                String timerDesc = name != null ? name + " (ID: " + id + ")" : "ID: " + id;
                logger.info("Timer {} stopped after {}ms", timerDesc, getElapsedTimeInMs());
            } finally {
                instances.remove(id);
                if (maxRuntimeThread != null && maxRuntimeThread.isAlive()) {
                    maxRuntimeThread.interrupt();
                }
            }
        }

        /**
         * Section information containing timestamp and optional label.
         */
        private record Section(long timestamp, String label) {
        }
    }
}