package com.medical.threadCreation;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ThreadPoolExample {

    public static void main(String[] args) throws InterruptedException {
        int numTasks = 10;

        long start = System.currentTimeMillis();

        // Thread pool with 4 threads
        ExecutorService executor = Executors.newFixedThreadPool(4);

        for (int i = 0; i < numTasks; i++) {
            int taskId = i;
            executor.submit(() -> {
                try {
                    // Simulate work
                    Thread.sleep(500);
                    System.out.println("Task " + taskId + " done by " + Thread.currentThread().getName());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.MINUTES);

        long end = System.currentTimeMillis();
        System.out.println("ThreadPool total time: " + (end - start) + " ms");
    }
}
