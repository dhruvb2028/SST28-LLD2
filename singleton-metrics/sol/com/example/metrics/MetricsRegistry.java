package com.example.metrics;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

// Singleton registry for metrics counters
// using static holder pattern so it's lazy + thread-safe without locking getInstance()
public class MetricsRegistry implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Map<String, Long> counters = new HashMap<>();

    // inner class is only loaded when getInstance() is first called
    private static final class Holder {
        static final MetricsRegistry INSTANCE = new MetricsRegistry();
    }

    // private so no one can call new MetricsRegistry() directly
    // the synchronized check blocks reflection attacks too
    private MetricsRegistry() {
        synchronized (MetricsRegistry.class) {
            if (Holder.INSTANCE != null) {
                throw new IllegalStateException("already instantiated - use getInstance()");
            }
        }
    }

    public static MetricsRegistry getInstance() {
        return Holder.INSTANCE;
    }

    public synchronized void setCount(String key, long value) {
        counters.put(key, value);
    }

    public synchronized void increment(String key) {
        counters.put(key, getCount(key) + 1);
    }

    public synchronized long getCount(String key) {
        return counters.getOrDefault(key, 0L);
    }

    public synchronized Map<String, Long> getAll() {
        return Collections.unmodifiableMap(new HashMap<>(counters));
    }

    // makes sure deserialization doesn't create a new instance
    protected Object readResolve() {
        return getInstance();
    }
}
