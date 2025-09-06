package com.medical.threadCreation;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ThreadPoolOptimalChart {

    private static final int NUM_TASKS = 100;

    public static void main(String[] args) throws Exception {
        int[] poolSizes = {1, 2, 4, 8, 16};

        DefaultCategoryDataset cpuDataset = new DefaultCategoryDataset();
        DefaultCategoryDataset ioDataset = new DefaultCategoryDataset();

        for (int threads : poolSizes) {
            long cpuTime = benchmarkThreads(threads, true);
            long ioTime = benchmarkThreads(threads, false);

            cpuDataset.addValue(cpuTime, "CPU-bound", String.valueOf(threads));
            ioDataset.addValue(ioTime, "IO-bound", String.valueOf(threads));

            System.out.printf("Threads=%d -> CPU=%dms, IO=%dms%n", threads, cpuTime, ioTime);
        }

        // Chart for CPU-bound
        JFreeChart cpuChart = ChartFactory.createLineChart(
                "CPU-bound Task Performance",
                "Thread Pool Size",
                "Execution Time (ms)",
                cpuDataset
        );
        ChartUtils.saveChartAsPNG(new File("cpu_task_chart.png"), cpuChart, 800, 600);

        // Chart for IO-bound
        JFreeChart ioChart = ChartFactory.createLineChart(
                "IO-bound Task Performance",
                "Thread Pool Size",
                "Execution Time (ms)",
                ioDataset
        );
        ChartUtils.saveChartAsPNG(new File("io_task_chart.png"), ioChart, 800, 600);

        System.out.println("Charts saved: cpu_task_chart.png and io_task_chart.png");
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
