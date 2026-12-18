package com.utility.mutithread;

import java.util.HashMap;
import java.util.Map;

// [Concept] HashMap is NOT thread-safe: 2 threads putting at the same time can corrupt it,
// so map.size() can come out less than 200000 (records lost).
public class HashMapDemo {
    // [Concept] one HashMap shared by both threads
    static Map<Integer, String> map = new HashMap<>();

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
