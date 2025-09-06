package com.medical.threadCreation;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ThreadPoolComparisonChart {

    private static final int NUM_TASKS = 100;

    public static void main(String[] args) throws Exception {
        int[] poolSizes = {1, 2, 4, 8, 16};

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        for (int threads : poolSizes) {
            long cpuTime = benchmarkThreads(threads, true);
            long ioTime = benchmarkThreads(threads, false);

            dataset.addValue(cpuTime, "CPU-bound", String.valueOf(threads));
            dataset.addValue(ioTime, "IO-bound", String.valueOf(threads));

            System.out.printf("Threads=%d -> CPU=%dms, IO=%dms%n", threads, cpuTime, ioTime);
        }

        // Create combined chart
        JFreeChart chart = ChartFactory.createLineChart(
                "Thread Pool Performance: CPU vs IO-bound Tasks",
                "Thread Pool Size",
                "Execution Time (ms)",
                dataset
        );

        ChartUtils.saveChartAsPNG(new File("thread_pool_comparison.png"), chart, 1000, 600);
        System.out.println("Chart saved as thread_pool_comparison.png");
    }

    private static long benchmarkThreads(int numThreads, boolean cpuBound) throws InterruptedException {
        long start = System.currentTimeMillis();
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);

        for (int i = 0; i < NUM_TASKS; i++) {
            executor.submit(() -> {
                if (cpuBound) {
                    // CPU-intensive task
                    long sum = 0;
                    for (int j = 0; j < 1_000_000; j++) sum += j;
                } else {
                    // IO-intensive task
                    try { Thread.sleep(50); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.MINUTES);
        return System.currentTimeMillis() - start;
    }
}
