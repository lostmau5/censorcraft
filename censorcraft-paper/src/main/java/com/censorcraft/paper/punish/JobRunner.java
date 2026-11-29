package com.censorcraft.paper.punish;

import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;

/** Runs queued {@link Job}s on the main thread with a small per-tick time budget. */
public final class JobRunner extends BukkitRunnable {

    private static final long BUDGET_NANOS = 8_000_000L; // 8 ms per tick, shared by all jobs
    private final List<Job> jobs = new ArrayList<>();

    public void add(Job job) {
        jobs.add(job);
    }

    @Override
    public void run() {
        if (jobs.isEmpty()) return;
        long deadline = System.nanoTime() + BUDGET_NANOS;
        jobs.removeIf(job -> {
            try {
                return job.tick(deadline);
            } catch (Throwable t) {
                return true; // drop broken jobs rather than retrying forever
            }
        });
    }
}
