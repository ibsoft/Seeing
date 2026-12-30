package org.ibsoft.updates;
import android.app.job.JobService;
import android.app.job.JobParameters;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
public final class UpdateJobService extends JobService {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private Future<?> task;
    private volatile boolean stopped;
    @Override public boolean onStartJob(JobParameters params) {
        stopped = false;
        task = executor.submit(() -> {
            // The daily OS schedule already controls cadence. Do not apply the
            // foreground cooldown again: flex windows may start before 24h.
            if (StoreUpdates.enabled(getApplicationContext())) {
                StoreUpdates.check(getApplicationContext(), true);
            }
            if (!stopped) jobFinished(params, false);
        });
        return true;
    }
    @Override public boolean onStopJob(JobParameters params) {
        stopped = true;
        if (task != null) task.cancel(true);
        return false;
    }
    @Override public void onDestroy() { executor.shutdownNow(); super.onDestroy(); }
}
