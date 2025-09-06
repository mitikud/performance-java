package com.medical.BenchmarkingMultithreadedJMH;

import javax.management.MBeanServer;
import javax.management.ObjectName;
import java.lang.management.ManagementFactory;

public class KafkaMetricsDemo {
    public static void main(String[] args) throws Exception {
        MBeanServer mbs = ManagementFactory.getPlatformMBeanServer();

        ObjectName objName = new ObjectName("kafka.producer:type=producer-metrics,client-id=producer-1");

        Double requestLatency = (Double) mbs.getAttribute(objName, "request-latency-avg");
        Double batchSize = (Double) mbs.getAttribute(objName, "batch-size-avg");

        System.out.println("Producer avg latency: " + requestLatency + " ms");
        System.out.println("Producer avg batch size: " + batchSize + " bytes");
    }
}
