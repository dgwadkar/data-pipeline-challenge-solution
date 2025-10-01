package cloud.celonis.data.pipeline.challenge.worker.service;

import cloud.celonis.data.pipeline.challenge.worker.messaging.JobCompletionNotifier;
import cloud.celonis.data.pipeline.challenge.worker.persistence.Log;
import cloud.celonis.data.pipeline.challenge.worker.persistence.LogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class JobExecutor {
    
    private final LogRepository logRepository;
    private final JobCompletionNotifier jobCompletionNotifier;
    
    private static final int TOTAL_LOGS = 100;
    private static final int LOG_INTERVAL_MS = 100;
    private static final int EXECUTION_DURATION_SECONDS = 10;
    
    public void executeJob(Long jobId, String clientId) {
        log.info("Starting job execution for job ID: {} and client: {}", jobId, clientId);
        
        try {
            // Create 100 log entries with 100ms intervals over 10 seconds
            for (int i = 1; i <= TOTAL_LOGS; i++) {
                createLogEntry(jobId, i);
                
                // Sleep for 100ms between log entries
                if (i < TOTAL_LOGS) {
                    TimeUnit.MILLISECONDS.sleep(LOG_INTERVAL_MS);
                }
            }
            
            log.info("Job execution completed successfully for job ID: {}", jobId);
            
            // Notify orchestrator of completion
            jobCompletionNotifier.notifyJobCompletion(
                    jobId, 
                    "DONE", 
                    TOTAL_LOGS, 
                    null
            );
            
        } catch (InterruptedException e) {
            log.error("Job execution interrupted for job ID: {}", jobId, e);
            Thread.currentThread().interrupt();
            
            // Notify orchestrator of failure
            jobCompletionNotifier.notifyJobCompletion(
                    jobId, 
                    "FAILED", 
                    0, 
                    "Job execution was interrupted: " + e.getMessage()
            );
            
        } catch (Exception e) {
            log.error("Job execution failed for job ID: {}", jobId, e);
            
            // Notify orchestrator of failure
            jobCompletionNotifier.notifyJobCompletion(
                    jobId, 
                    "FAILED", 
                    0, 
                    "Job execution failed: " + e.getMessage()
            );
        }
    }
    
    private void createLogEntry(Long jobId, int sequenceNumber) {
        try {
            String message = String.format("Log entry %d for job %d at %s", 
                    sequenceNumber, jobId, LocalDateTime.now());
            
            Log dbLog = Log.builder()
                    .jobId(jobId)
                    .message(message)
                    .sequenceNumber(sequenceNumber)
                    .createdAt(LocalDateTime.now())
                    .build();
            
            logRepository.save(dbLog);
            
            if (sequenceNumber % 10 == 0) {
                log.info("Created log entry {} for job {}", sequenceNumber, jobId);
            }
            
        } catch (Exception e) {
            log.error("Failed to create log entry {} for job {}", sequenceNumber, jobId, e);
            throw new RuntimeException("Failed to create log entry", e);
        }
    }
}
