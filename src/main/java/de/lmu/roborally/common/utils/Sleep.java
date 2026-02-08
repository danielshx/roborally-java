package de.lmu.roborally.common.utils;

/**
 * Utility class for sleep operations.
 * Provides methods to pause the current thread for a specified duration.
 */
public class Sleep {
    /**
     * Pauses the current thread for the specified number of milliseconds.
     *
     * @param millis The duration in milliseconds to sleep.
     */
    public static void synchronousSleep(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // Restore interrupted status
        }
    }
}
