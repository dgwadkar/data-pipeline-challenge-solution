package cloud.celonis.data.pipeline.challenge.orchestrator.service;

import cloud.celonis.data.pipeline.challenge.orchestrator.dto.JobResponse;
import cloud.celonis.data.pipeline.challenge.orchestrator.dto.JobStatusResponse;
import cloud.celonis.data.pipeline.challenge.orchestrator.messaging.JobMessageProducer;
import cloud.celonis.data.pipeline.challenge.orchestrator.persistence.Job;
import cloud.celonis.data.pipeline.challenge.orchestrator.persistence.JobRepository;
import cloud.celonis.data.pipeline.challenge.orchestrator.persistence.JobStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {
    
    @Mock
    private JobRepository jobRepository;
    
    @Mock
    private JobMessageProducer jobMessageProducer;
    
    @InjectMocks
    private JobService jobService;
    
    private Job testJob;
    
    @BeforeEach
    void setUp() {
        testJob = Job.builder()
                .id(1L)
                .clientId("test-client")
                .status(JobStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .retryCount(0)
                .maxRetries(3)
                .build();
    }
    
    @Test
    void createJob_ShouldCreateJobAndSendMessage() {
        // Given
        String clientId = "test-client";
        when(jobRepository.save(any(Job.class))).thenReturn(testJob);
        
        // When
        JobResponse response = jobService.createJob(clientId);
        
        // Then
        assertNotNull(response);
        assertEquals(testJob.getId(), response.getJobId());
        assertEquals(testJob.getClientId(), response.getClientId());
        assertEquals(JobStatus.PENDING, response.getStatus());
        
        verify(jobRepository).save(any(Job.class));
        verify(jobMessageProducer).sendJobExecutionMessage(any());
    }
    
    @Test
    void getJobStatus_WhenJobExists_ShouldReturnJobStatus() {
        // Given
        Long jobId = 1L;
        when(jobRepository.findById(jobId)).thenReturn(Optional.of(testJob));
        
        // When
        Optional<JobStatusResponse> result = jobService.getJobStatus(jobId);
        
        // Then
        assertTrue(result.isPresent());
        assertEquals(testJob.getId(), result.get().getJobId());
        assertEquals(testJob.getStatus(), result.get().getStatus());
    }
    
    @Test
    void getJobStatus_WhenJobNotExists_ShouldReturnEmpty() {
        // Given
        Long jobId = 999L;
        when(jobRepository.findById(jobId)).thenReturn(Optional.empty());
        
        // When
        Optional<JobStatusResponse> result = jobService.getJobStatus(jobId);
        
        // Then
        assertFalse(result.isPresent());
    }
    
    @Test
    void updateJobStatus_WhenJobExists_ShouldUpdateStatus() {
        // Given
        Long jobId = 1L;
        JobStatus newStatus = JobStatus.RUNNING;
        String errorMessage = null;
        
        when(jobRepository.findById(jobId)).thenReturn(Optional.of(testJob));
        when(jobRepository.save(any(Job.class))).thenReturn(testJob);
        
        // When
        jobService.updateJobStatus(jobId, newStatus, errorMessage);
        
        // Then
        verify(jobRepository).findById(jobId);
        verify(jobRepository).save(any(Job.class));
    }
}
