package com.medical.threadCreation;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ThreadOverheadDemo {

    private static final int NUM_TASKS = 1000; // Many small tasks
    private static final int TASK_SLEEP_MS = 5; // Simulate small work

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Manual Threads ===");
        runManualThreads();

        System.out.println("\n=== Thread Pool ===");
        runThreadPool();
    }

    private static void runManualThreads() throws InterruptedException {
        long startTime = System.currentTimeMillis();
        long startMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < NUM_TASKS; i++) {
            Thread t = new Thread(() -> {
                try {
                    Thread.sleep(TASK_SLEEP_MS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            t.start();
            threads.add(t);
        }

        for (Thread t : threads) {
            t.join();
        }

        long endTime = System.currentTimeMillis();
        long endMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

        System.out.println("Time taken: " + (endTime - startTime) + " ms");
        System.out.println("Memory used: " + (endMemory - startMemory) / 1024 + " KB");
    }

    private static void runThreadPool() throws InterruptedException {
        long startTime = System.currentTimeMillis();
        long startMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

        ExecutorService executor = Executors.newFixedThreadPool(20); // Reuse 20 threads
        for (int i = 0; i < NUM_TASKS; i++) {
            executor.submit(() -> {
                try {
                    Thread.sleep(TASK_SLEEP_MS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.MINUTES);

        long endTime = System.currentTimeMillis();
        long endMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

        System.out.println("Time taken: " + (endTime - startTime) + " ms");
        System.out.println("Memory used: " + (endMemory - startMemory) / 1024 + " KB");
    }
}
