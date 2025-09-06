package com.medical.threadCreation;

import java.util.ArrayList;
import java.util.List;

public class ManualThreadExample {

    public static void main(String[] args) throws InterruptedException {
        int numTasks = 10;

        long start = System.currentTimeMillis();

        List<Thread> threads = new ArrayList<>();

        for(int i = 0; i < numTasks; i++){
            int taskId = i;
            Thread t = new Thread(() -> {
                try {
                    // Simulate work
                    Thread.sleep(500);
                    System.out.println("Task " + taskId + " done by " + Thread.currentThread().getName());
                }catch (InterruptedException e){
                    Thread.currentThread().interrupt();
                }

            }
            );
            t.start();
            threads.add(t);
        }
        // Wait for all threads to finish
        for (Thread t : threads) {
            t.join();
        }
        long end = System.currentTimeMillis();
        System.out.println("Manual threads total time: " + (end - start) + " ms");
    }
}
