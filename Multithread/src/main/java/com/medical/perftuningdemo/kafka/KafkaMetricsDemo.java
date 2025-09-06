package com.medical.perftuningdemo.kafka;

import javax.management.MBeanServer;
import javax.management.ObjectName;
import java.lang.management.ManagementFactory;

public class KafkaMetricsDemo {

    public static void main(String[] args) throws Exception {
        MBeanServer mbs = ManagementFactory.getPlatformMBeanServer();
        ObjectName obj = new ObjectName("kafka.producer:type=producer-metrics,client-id=producer-1");

        Double latency = (Double) mbs.getAttribute(obj, "request-latency-avg");
        Double batchSize = (Double) mbs.getAttribute(obj, "batch-size-avg");

        System.out.println("Avg producer latency: " + latency + " ms");
        System.out.println("Avg batch size: " + batchSize + " bytes");
    }
}
