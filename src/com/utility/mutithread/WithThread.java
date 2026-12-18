package com.utility.mutithread;

// [Concept] WITH threads: JAVA and SQL uploads run AT THE SAME TIME in two threads.
// Total is about 3 seconds instead of 6. That is the benefit of multithreading.
public class WithThread {
    void main() throws InterruptedException {
        long startTime = System.currentTimeMillis(); // this is done by main thread
        // Create a custom thread to upload java videos
        // [Concept] new Thread(lambda): creates a thread object; the lambda is the Runnable task it will run
        // [Concept] checked InterruptedException inside the lambda must be caught, so we wrap it in RuntimeException
        Thread t1 = new Thread(() -> {
                try {
                    uploadVideos("JAVA");
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            });  // T1

        // Create a custom thread to upload SQL videos
        Thread t2 = new Thread(() -> {
            try {
                uploadVideos("SQL");
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }  ); // T2

        // start the threads
        // [Concept] start(): creates a NEW thread and runs the task in parallel (calling run() directly would NOT create a thread)
        t1.start();
        t2.start();

        // delay main until the custom threads are done

        // [Concept] join(): the main thread WAITS here until that thread finishes
        t1.join(); // main will wait for further execution until t1 is done
        t2.join(); // main will wait for further execution until t2 is done

        IO.println("All uploads took " + (System.currentTimeMillis() - startTime) + " ms"); // main thread doing this
    }
    // 3 threads at play : t1 t2 main

    static void uploadVideos(String course) throws InterruptedException {
        for(int i=1;i<=3;i++){
            IO.println("Thread " + Thread.currentThread().getName()
                    + " is uploading " + course + " video " + i);
            Thread.sleep(1000);

        }
    }
}
