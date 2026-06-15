package com.example.toyproject.batch;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BatchScheduler {

    private final JobLauncher jobLauncher;
    private final Job enrichOrderJob;

    public BatchScheduler(JobLauncher jobLauncher, Job enrichOrderJob) {
        this.jobLauncher = jobLauncher;
        this.enrichOrderJob = enrichOrderJob;
    }

    // 🕒 AUTOMATIC TRIGGER: Runs everyday at exactly 9:10 PM (21:10)
    @Scheduled(cron = "0 17 21 * * *")
    public void runBatchJobAutomatically() {
        System.out.println("⏰ Clock struck 21:10! Triggering Scheduled Batch Job...");
        triggerJob();
    }

    // 🕹️ MANUAL TRIGGER: Call this method directly whenever you want to force execution
    public void triggerJob() {
        try {
            JobParameters params = new JobParametersBuilder()
                    .addLong("timestamp", System.currentTimeMillis()) // Unique parameter so Spring allows re-running the same job
                    .toJobParameters();

            jobLauncher.run(enrichOrderJob, params);
            System.out.println("✅ Batch Job completed successfully.");
        } catch (Exception e) {
            System.out.println("❌ Batch Job failed to launch: " + e.getMessage());
        }
    }
}