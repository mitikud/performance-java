package com.medical.threadCreation;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ThreadOverheadTimeMemory {

    private static final int TASK_SLEEP_MS = 5;

    public static void main(String[] args) throws Exception {
        int[] taskCounts = {100, 500, 1000, 2000, 5000};

        DefaultCategoryDataset timeDataset = new DefaultCategoryDataset();
        DefaultCategoryDataset memoryDataset = new DefaultCategoryDataset();

        for (int numTasks : taskCounts) {
            Result manualResult = measureManualThreads(numTasks);
            Result poolResult = measureThreadPool(numTasks);

            timeDataset.addValue(manualResult.timeMs, "Manual Threads", String.valueOf(numTasks));
            timeDataset.addValue(poolResult.timeMs, "Thread Pool", String.valueOf(numTasks));

            memoryDataset.addValue(manualResult.memoryKb, "Manual Threads", String.valueOf(numTasks));
            memoryDataset.addValue(poolResult.memoryKb, "Thread Pool", String.valueOf(numTasks));
        }

        // Create chart
        JFreeChart chart = ChartFactory.createLineChart(
                "Thread Overhead: Time & Memory",
                "Number of Tasks",
                "Time (ms)",
                timeDataset
        );

        CategoryPlot plot = chart.getCategoryPlot();

        // Secondary axis for memory
        NumberAxis memoryAxis = new NumberAxis("Memory (KB)");
        plot.setRangeAxis(1, memoryAxis);

        LineAndShapeRenderer renderer2 = new LineAndShapeRenderer();
        plot.setDataset(1, memoryDataset);
        plot.mapDatasetToRangeAxis(1, 1);
        plot.setRenderer(1, renderer2);

        // Save chart
        ChartUtils.saveChartAsPNG(new File("thread_overhead_time_memory.png"), chart, 1000, 600);
        System.out.println("Chart saved as thread_overhead_time_memory.png");

        // Optional: display chart in GUI
        JFrame frame = new JFrame("Thread Overhead Chart");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.add(new ChartPanel(chart));
        frame.pack();
        frame.setVisible(true);
    }

    static class Result {
        long timeMs;
        long memoryKb;
        Result(long t, long m) { timeMs = t; memoryKb = m; }
    }

    private static Result measureManualThreads(int numTasks) throws InterruptedException {
        long memBefore = usedMemory();
        long start = System.currentTimeMillis();

        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < numTasks; i++) {
            Thread t = new Thread(() -> {
                try { Thread.sleep(TASK_SLEEP_MS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            });
            t.start();
            threads.add(t);
        }
        for (Thread t : threads) t.join();

        long end = System.currentTimeMillis();
        long memAfter = usedMemory();
        return new Result(end - start, memAfter - memBefore);
    }

    private static Result measureThreadPool(int numTasks) throws InterruptedException {
        long memBefore = usedMemory();
        long start = System.currentTimeMillis();

        ExecutorService executor = Executors.newFixedThreadPool(20);
        for (int i = 0; i < numTasks; i++) {
            executor.submit(() -> {
                try { Thread.sleep(TASK_SLEEP_MS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            });
        }
        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.MINUTES);

        long end = System.currentTimeMillis();
        long memAfter = usedMemory();
        return new Result(end - start, memAfter - memBefore);
    }

    private static long usedMemory() {
        Runtime runtime = Runtime.getRuntime();
        return (runtime.totalMemory() - runtime.freeMemory()) / 1024; // KB
    }
}
