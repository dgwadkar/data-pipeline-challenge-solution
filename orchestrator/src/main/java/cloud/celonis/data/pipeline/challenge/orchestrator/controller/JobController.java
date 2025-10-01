package cloud.celonis.data.pipeline.challenge.orchestrator.controller;

import cloud.celonis.data.pipeline.challenge.orchestrator.dto.JobRequest;
import cloud.celonis.data.pipeline.challenge.orchestrator.dto.JobResponse;
import cloud.celonis.data.pipeline.challenge.orchestrator.dto.JobStatusResponse;
import cloud.celonis.data.pipeline.challenge.orchestrator.persistence.JobStatus;
import cloud.celonis.data.pipeline.challenge.orchestrator.service.JobService;
import cloud.celonis.data.pipeline.challenge.orchestrator.ratelimit.ClientRateLimiter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@Slf4j
public class JobController {
    
    private final JobService jobService;
    private final ClientRateLimiter clientRateLimiter;
    
    @PostMapping
    public ResponseEntity<JobResponse> submitJob(@Valid @RequestBody JobRequest request) {
        log.info("Received job submission request for client: {}", request.getClientId());
        
        try {
            // Per-client rate limiting
            boolean allowed = clientRateLimiter.tryAcquire(request.getClientId());
            if (!allowed) {
                long retryAfterSec = clientRateLimiter.retryAfterSeconds(request.getClientId());
                log.warn("Rate limit exceeded for client: {}. Retry after {}s", request.getClientId(), retryAfterSec);
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                        .header("Retry-After", String.valueOf(retryAfterSec))
                        .build();
            }
            JobResponse response = jobService.createJob(request.getClientId());
            log.info("Job submitted successfully with ID: {}", response.getJobId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("Failed to submit job for client: {}", request.getClientId(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/{jobId}")
    public ResponseEntity<JobStatusResponse> getJobStatus(@PathVariable Long jobId) {
        log.debug("Getting status for job ID: {}", jobId);
        
        Optional<JobStatusResponse> jobStatus = jobService.getJobStatus(jobId);
        
        if (jobStatus.isPresent()) {
            return ResponseEntity.ok(jobStatus.get());
        } else {
            log.warn("Job not found with ID: {}", jobId);
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping
    public ResponseEntity<Page<JobStatusResponse>> listJobs(
            @RequestParam(required = false) JobStatus status,
            @RequestParam(required = false) String clientId,
            @PageableDefault(size = 20) Pageable pageable) {
        
        log.debug("Listing jobs with status: {}, clientId: {}", status, clientId);
        
        try {
            Page<JobStatusResponse> jobs = jobService.listJobs(status, clientId, pageable);
            return ResponseEntity.ok(jobs);
        } catch (Exception e) {
            log.error("Failed to list jobs", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
