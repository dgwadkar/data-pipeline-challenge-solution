package cloud.celonis.data.pipeline.challenge.orchestrator.service;

import cloud.celonis.data.pipeline.challenge.orchestrator.dto.JobResponse;
import cloud.celonis.data.pipeline.challenge.orchestrator.dto.JobStatusResponse;
import cloud.celonis.data.pipeline.challenge.orchestrator.messaging.JobExecutionMessage;
import cloud.celonis.data.pipeline.challenge.orchestrator.messaging.JobMessageProducer;
import cloud.celonis.data.pipeline.challenge.orchestrator.persistence.Job;
import cloud.celonis.data.pipeline.challenge.orchestrator.persistence.JobRepository;
import cloud.celonis.data.pipeline.challenge.orchestrator.persistence.JobStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class JobService {
    
    private final JobRepository jobRepository;
    private final JobMessageProducer jobMessageProducer;
    
    public JobResponse createJob(String clientId) {
        log.info("Creating job for client: {}", clientId);
        
        Job job = Job.builder()
                .clientId(clientId)
                .status(JobStatus.PENDING)
                .retryCount(0)
                .maxRetries(3)
                .build();
        
        job = jobRepository.save(job);
        log.info("Job created with ID: {}", job.getId());
        
        // Send message to worker for execution
        JobExecutionMessage message = JobExecutionMessage.builder()
                .jobId(job.getId())
                .clientId(job.getClientId())
                .retryCount(job.getRetryCount())
                .maxRetries(job.getMaxRetries())
                .build();
        
        jobMessageProducer.sendJobExecutionMessage(message);
        log.info("Job execution message sent for job ID: {}", job.getId());
        
        return mapToJobResponse(job);
    }
    
    @Transactional(readOnly = true)
    public Optional<JobStatusResponse> getJobStatus(Long jobId) {
        log.debug("Getting status for job ID: {}", jobId);
        
        return jobRepository.findById(jobId)
                .map(this::mapToJobStatusResponse);
    }
    
    @Transactional(readOnly = true)
    public Page<JobStatusResponse> listJobs(JobStatus status, String clientId, Pageable pageable) {
        log.debug("Listing jobs with status: {}, clientId: {}", status, clientId);
        
        return jobRepository.findByStatusAndClientIdOptional(status, clientId, pageable)
                .map(this::mapToJobStatusResponse);
    }
    
    public void updateJobStatus(Long jobId, JobStatus status, String errorMessage) {
        log.info("Updating job {} status to {} with error: {}", jobId, status, errorMessage);
        
        Optional<Job> jobOpt = jobRepository.findById(jobId);
        if (jobOpt.isPresent()) {
            Job job = jobOpt.get();
            job.setStatus(status);
            job.setErrorMessage(errorMessage);
            
            if (status == JobStatus.RUNNING && job.getStartedAt() == null) {
                job.setStartedAt(LocalDateTime.now());
            } else if (status == JobStatus.DONE || status == JobStatus.FAILED) {
                job.setCompletedAt(LocalDateTime.now());
            }
            
            jobRepository.save(job);
            log.info("Job {} status updated to {}", jobId, status);
        } else {
            log.warn("Job {} not found for status update", jobId);
        }
    }
    
    private JobResponse mapToJobResponse(Job job) {
        return JobResponse.builder()
                .jobId(job.getId())
                .status(job.getStatus())
                .createdAt(job.getCreatedAt())
                .startedAt(job.getStartedAt())
                .completedAt(job.getCompletedAt())
                .clientId(job.getClientId())
                .retryCount(job.getRetryCount())
                .maxRetries(job.getMaxRetries())
                .errorMessage(job.getErrorMessage())
                .build();
    }
    
    private JobStatusResponse mapToJobStatusResponse(Job job) {
        JobStatusResponse.JobProgress progress = null;
        
        // Calculate progress for running jobs
        if (job.getStatus() == JobStatus.RUNNING) {
            // For now, we'll set a default progress since we don't have real-time log count
            // In a real implementation, this would query the worker database or use a cache
            progress = JobStatusResponse.JobProgress.builder()
                    .totalLogs(100) // Expected total logs
                    .completedLogs(0) // Would be calculated from worker logs
                    .percentage(0.0)
                    .build();
        }
        
        return JobStatusResponse.builder()
                .jobId(job.getId())
                .status(job.getStatus())
                .createdAt(job.getCreatedAt())
                .startedAt(job.getStartedAt())
                .completedAt(job.getCompletedAt())
                .clientId(job.getClientId())
                .retryCount(job.getRetryCount())
                .maxRetries(job.getMaxRetries())
                .errorMessage(job.getErrorMessage())
                .progress(progress)
                .build();
    }
}
