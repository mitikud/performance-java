package com.medical.threadPool;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class MultiThreadTuningDemo {
    public static void main(String[] args) throws InterruptedException {
        int cores = Runtime.getRuntime().availableProcessors();

        System.out.println("the number of cores = "+ cores);
        // Thread pool sized based on CPU cores
        ExecutorService executor = Executors.newFixedThreadPool(cores);

        // Submit tasks
        for (int i = 0; i < 20; i++) {
            int taskId = i;
            executor.submit(() -> {
                System.out.println("Running task " + taskId +
                        " on " + Thread.currentThread().getName());
                // simulate CPU work
                fibonacci(30);
            });
        }

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);
    }

    private static long fibonacci(int n) {
        if (n <= 1) return n;
        return fibonacci(n - 1) + fibonacci(n - 2);
    }
}
