package com.utility.mutithread;

// [Concept] WITHOUT threads: everything runs one after another on the 'main' thread.
// JAVA videos (3s) then SQL videos (3s) = about 6 seconds total.
public class WithoutThread {

    void main() throws InterruptedException {
        // [Concept] currentTimeMillis(): current time in ms, used to measure how long the work took
        long startTime = System.currentTimeMillis();
        uploadVideos("JAVA");
        uploadVideos("SQL");

        IO.println("All uploads took " + (System.currentTimeMillis() - startTime) + " ms");
    }

    static void uploadVideos(String course) throws InterruptedException {
        for(int i=1;i<=3;i++){
            // [Concept] Thread.currentThread().getName(): which thread is running this line (here always 'main')
            IO.println("Thread " + Thread.currentThread().getName()
                    + " is uploading " + course + " video " + i);
            // [Concept] Thread.sleep(1000): pause this thread for 1 second (pretend the upload takes time)
            Thread.sleep(1000);

        }
    }
}
