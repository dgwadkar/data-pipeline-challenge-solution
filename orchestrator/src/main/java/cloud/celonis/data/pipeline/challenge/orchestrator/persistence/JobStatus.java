package cloud.celonis.data.pipeline.challenge.orchestrator.persistence;

public enum JobStatus {
    PENDING,    // Job created, waiting to be processed
    RUNNING,    // Job is being executed by worker
    DONE,       // Job completed successfully
    FAILED,     // Job failed after max retries
    CANCELLED   // Job was cancelled
}
