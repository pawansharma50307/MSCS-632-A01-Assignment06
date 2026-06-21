import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;

/*
 * Shared task queue used by all worker threads.
 * ReentrantLock is used to prevent race conditions when
 * multiple threads access the queue simultaneously.
 */
class TaskQueue {
    private final Queue<String> queue = new LinkedList<>();
    private final ReentrantLock lock = new ReentrantLock();

    // Add a task to the queue safely
    public void addTask(String task) {
        lock.lock();
        try {
            queue.add(task);
        } finally {
            lock.unlock();
        }
    }

    // Retrieve and remove a task from the queue safely
    public String getTask() {
        lock.lock();
        try {
            return queue.poll(); // returns null if queue is empty
        } finally {
            lock.unlock();
        }
    }

    // Check if the queue is empty
    public boolean isEmpty() {
        lock.lock();
        try {
            return queue.isEmpty();
        } finally {
            lock.unlock();
        }
    }
}

/*
 * Worker thread class.
 * Each worker retrieves tasks, processes them,
 * and stores the result in a shared results list.
 */
class Worker implements Runnable {

    private final TaskQueue taskQueue;
    private final List<String> results;
    private final ReentrantLock resultLock;
    private final String workerName;

    public Worker(String workerName,
                  TaskQueue taskQueue,
                  List<String> results,
                  ReentrantLock resultLock) {

        this.workerName = workerName;
        this.taskQueue = taskQueue;
        this.results = results;
        this.resultLock = resultLock;
    }

    @Override
    public void run() {

        System.out.println(workerName + " started.");

        while (true) {

            // Get next available task
            String task = taskQueue.getTask();

            // Exit loop if no more tasks exist
            if (task == null) {
                break;
            }

            try {

                System.out.println(workerName +
                        " processing " + task);

                // Simulate computational work
                Thread.sleep(1000);

                // Example processing logic
                String result = task.toUpperCase();

                // Protect shared results list
                resultLock.lock();
                try {
                    results.add(workerName +
                            " processed -> " + result);
                } finally {
                    resultLock.unlock();
                }

            }
            catch (InterruptedException e) {

                // Handle thread interruption
                System.err.println(workerName +
                        " interrupted: " + e.getMessage());

                Thread.currentThread().interrupt();
            }
        }

        System.out.println(workerName + " completed.");
    }
}

public class DataProcessingSystem {

    public static void main(String[] args) {

        // Create shared task queue
        TaskQueue taskQueue = new TaskQueue();

        // Add sample tasks
        for (int i = 1; i <= 15; i++) {
            taskQueue.addTask("Task-" + i);
        }

        // Shared result storage
        List<String> results = new java.util.ArrayList<>();

        // Lock used when writing to results list
        ReentrantLock resultLock = new ReentrantLock();

        // Create thread pool with 4 worker threads
        ExecutorService executor =
                Executors.newFixedThreadPool(4);

        // Start workers
        for (int i = 1; i <= 4; i++) {
            executor.execute(
                    new Worker(
                            "Worker-" + i,
                            taskQueue,
                            results,
                            resultLock));
        }

        // Stop accepting new tasks
        executor.shutdown();

        // Wait until all workers finish
        while (!executor.isTerminated()) {
            // Busy wait
        }

        // Save results to file
        try (PrintWriter writer =
                     new PrintWriter(
                             new FileWriter("java_results.txt"))) {

            for (String result : results) {
                writer.println(result);
            }

            System.out.println(
                    "Results saved to java_results.txt");

        }
        catch (IOException e) {

            // Handle file writing errors
            System.err.println(
                    "File write error: " + e.getMessage());
        }

        // Display final results
        System.out.println("\nFinal Results:");

        for (String result : results) {
            System.out.println(result);
        }
    }
}