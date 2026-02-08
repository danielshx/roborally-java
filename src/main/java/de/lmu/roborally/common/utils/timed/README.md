# Timed Utility

The `Timed` class is a utility for measuring and logging the execution time of code blocks in a simple and efficient way. It is thread-safe and provides detailed timing information, including the ability to mark and log different sections within a timed block.

## Features

- **Easy to use:** Start timing with a single static method call.
- **Automatic logging:** Automatically logs the total execution time when the timer is closed.
- **Section timing:** Mark and label different sections within your code to measure their individual execution times.
- **Thread-safe:** Can be safely used across multiple threads.
- **Max runtime warnings:** Configure a maximum expected runtime and get a warning if it's exceeded.
- **Fluent interface:** Chain method calls for a clean and readable syntax.
- **`AutoCloseable`:** Use with `try-with-resources` for automatic start and stop of the timer.

## Usage

### Basic Timing

The easiest way to time a block of code is to use the `run` method or a `try-with-resources` block.

#### Using `Timed.run()`

For simple blocks of code that don't return a value.

```java
import de.lmu.roborally.common.utils.timed.Timed;

public class MyClass {
    public void myMethod() {
        Timed.run(MyClass.class, () -> {
            // Your code to be timed here
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });
    }
}
```

#### Using `Timed.runWithResult()`

For blocks of code that return a value.

```java
import de.lmu.roborally.common.utils.timed.Timed;

public class MyService {
    public String fetchData() {
        return Timed.runWithResult(MyService.class, () -> {
            // Simulate a network call
            try {
                Thread.sleep(250);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            return "Some data";
        });
    }
}
```

#### Using `try-with-resources`

This is the most flexible approach and allows for more complex scenarios, like section timing. The timer stops automatically when the `try` block is exited.

```java
import de.lmu.roborally.common.utils.timed.Timed;
import de.lmu.roborally.common.utils.timed.Timed.Timer;

public class MyAdvancedClass {
    public void process() {
        try (Timer timer = Timed.start(MyAdvancedClass.class, "ProcessingTask")) {
            // Code for the first part of the task
            timer.section("Initialization");

            // Code for the second part
            timer.section("Data Fetching");

            // And so on...
        } // Timer is automatically closed and logged here
    }
}
```

### Timing with Sections

You can divide your timed code into sections to get more granular timing information.

```java
try (Timer timer = Timed.start(MyClass.class, "Complex Operation")) {
    // Step 1
    Thread.sleep(50);
    timer.section("Step 1: Configuration");

    // Step 2
    Thread.sleep(100);
    timer.section("Step 2: Execution");

    // Step 3
    Thread.sleep(75);
    timer.section("Step 3: Finalization");
}
```

This will produce a log output detailing the time taken for each section and the total time.

### Max Runtime Warning

You can set a maximum expected runtime for a timer. If the execution takes longer, a warning will be logged.

```java
// This will log a warning if the block takes more than 100ms to execute.
try (Timer timer = Timed.start(MyClass.class, "Time-critical task", 100)) {
    Thread.sleep(150);
}
```

