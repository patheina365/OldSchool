package com.oldschool.player;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** One background worker for the whole app (library scan, album art). */
public final class Bg {
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();

    private Bg() {
    }

    public static void run(Runnable r) {
        WORKER.execute(r);
    }
}
