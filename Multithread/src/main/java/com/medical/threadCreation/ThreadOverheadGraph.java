package com.medical.threadCreation;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ThreadOverheadGraph {

    public static void main(String[] args) throws Exception {
        int[] taskCounts = {100, 500, 1000, 2000, 5000};
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        for (int numTasks : taskCounts) {
            long manualTime = runManualThreads(numTasks);
            long poolTime = runThreadPool(numTasks);

            dataset.addValue(manualTime, "Manual Threads", String.valueOf(numTasks));
            dataset.addValue(poolTime, "Thread Pool", String.valueOf(numTasks));
        }

        // Create chart
        JFreeChart chart = ChartFactory.createLineChart(
                "Thread Overhead Comparison",
                "Number of Tasks",
                "Execution Time (ms)",
                dataset
        );

        ChartUtils.saveChartAsPNG(new File("thread_overhead.png"), chart, 800, 600);
        System.out.println("Chart saved as thread_overhead.png");
    }

    private static long runManualThreads(int numTasks) throws InterruptedException {
        long start = System.currentTimeMillis();
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < numTasks; i++) {
            Thread t = new Thread(() -> {
                try { Thread.sleep(5); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            });
            t.start();
            threads.add(t);
        }
        for (Thread t : threads) t.join();
        return System.currentTimeMillis() - start;
    }

    private static long runThreadPool(int numTasks) throws InterruptedException {
        long start = System.currentTimeMillis();
        ExecutorService executor = Executors.newFixedThreadPool(20);
        for (int i = 0; i < numTasks; i++) {
            executor.submit(() -> {
                try { Thread.sleep(5); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            });
        }
        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.MINUTES);
        return System.currentTimeMillis() - start;
    }
}
