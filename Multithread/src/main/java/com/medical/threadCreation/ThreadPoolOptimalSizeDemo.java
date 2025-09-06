package com.medical.threadCreation;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ThreadPoolOptimalSizeDemo {

    public static void main(String[] args) throws InterruptedException {
        int numTasks = 100; // number of tasks

        System.out.println("=== CPU-bound tasks ===");
        testOptimalThreads(numTasks, true);

        System.out.println("\n=== IO-bound tasks ===");
        testOptimalThreads(numTasks, false);
    }

    private static void testOptimalThreads(int numTasks, boolean cpuBound) throws InterruptedException {
        int maxThreads = 16; // test different pool sizes
        for (int threads = 1; threads <= maxThreads; threads *= 2) {
            long start = System.currentTimeMillis();
            ExecutorService executor = Executors.newFixedThreadPool(threads);

            for (int i = 0; i < numTasks; i++) {
                executor.submit(() -> {
                    if (cpuBound) {
                        // CPU-bound: compute-intensive task
                        long sum = 0;
                        for (int j = 0; j < 1_000_000; j++) sum += j;
                    } else {
                        // IO-bound: simulate waiting
                        try { Thread.sleep(50); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                    }
                });
            }

            executor.shutdown();
            executor.awaitTermination(10, TimeUnit.MINUTES);

            long end = System.currentTimeMillis();
            System.out.printf("Threads=%d -> Time=%d ms%n", threads, end - start);
        }
    }
}
