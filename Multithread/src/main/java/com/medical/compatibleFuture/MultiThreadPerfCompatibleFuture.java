package com.medical.compatibleFuture;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MultiThreadPerfCompatibleFuture {

    private static final int TASKS = 20;

    public static void main(String[] args) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(8); // tuned pool size

        List<CompletableFuture<Void>> futures = new ArrayList<>();

        long start = System.currentTimeMillis();

        for (int i = 0; i < TASKS; i++) {
            int taskId = i;
            futures.add(CompletableFuture.runAsync(() -> {
                processTask(taskId);
            }, executor));
        }

        // Wait for all tasks
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        long end = System.currentTimeMillis();
        System.out.println("All tasks completed in " + (end - start) + " ms");

        executor.shutdown();
    }

    private static void processTask(int id) {
        try {
            Thread.sleep(500); // simulate workload
            System.out.println("Task " + id + " done by " + Thread.currentThread().getName());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
