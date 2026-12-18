package com.utility.mutithread;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// [Concept] ConcurrentHashMap IS thread-safe: many threads can put at the same time safely,
// so map.size() is always 200000. Use it instead of HashMap when threads share a map.
public class ConcurrentHashMapDemo {

    // [Concept] Map interface on the left, ConcurrentHashMap object on the right (polymorphism)
    static Map<Integer, String> map = new ConcurrentHashMap<>();

    void main() throws InterruptedException {

        Thread t1 = new Thread(()->{
            for(int i=1;i<=100000;i++){
                map.put(i, "Record " + i);
            }
        });
        Thread t2 = new Thread(()->{
            for(int i=100001;i<=200000;i++){
                map.put(i, "Record " + i);
            }
        });

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        IO.println("Number of records in Map: " + map.size());
    }
}
