package cloud.celonis.data.pipeline.challenge.worker.service;

import cloud.celonis.data.pipeline.challenge.worker.messaging.JobCompletionNotifier;
import cloud.celonis.data.pipeline.challenge.worker.persistence.Log;
import cloud.celonis.data.pipeline.challenge.worker.persistence.LogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobExecutorTest {
    
    @Mock
    private LogRepository logRepository;
    
    @Mock
    private JobCompletionNotifier jobCompletionNotifier;
    
    @InjectMocks
    private JobExecutor jobExecutor;
    
    private List<Log> savedLogs;
    
    @BeforeEach
    void setUp() {
        savedLogs = new ArrayList<>();
    }
    
    @Test
    void executeJob_ShouldCreateLogsAndNotifyCompletion() {
        // Given
        Long jobId = 1L;
        String clientId = "test-client";
        
        when(logRepository.save(any(Log.class))).thenAnswer(invocation -> {
            Log log = invocation.getArgument(0);
            savedLogs.add(log);
            return log;
        });
        
        // When
        jobExecutor.executeJob(jobId, clientId);
        
        // Then
        verify(logRepository, times(100)).save(any(Log.class));
        verify(jobCompletionNotifier).notifyJobCompletion(eq(jobId), eq("DONE"), eq(100), isNull());
        
        // Verify log entries were created with correct sequence numbers
        assertEquals(100, savedLogs.size());
        for (int i = 0; i < savedLogs.size(); i++) {
            assertEquals(jobId, savedLogs.get(i).getJobId());
            assertEquals(i + 1, savedLogs.get(i).getSequenceNumber());
            assertNotNull(savedLogs.get(i).getMessage());
        }
    }
    
    @Test
    void executeJob_WhenLogCreationFails_ShouldNotifyFailure() {
        // Given
        Long jobId = 1L;
        String clientId = "test-client";
        
        when(logRepository.save(any(Log.class)))
                .thenThrow(new RuntimeException("Database error"));
        
        // When
        jobExecutor.executeJob(jobId, clientId);
        
        // Then
        verify(jobCompletionNotifier).notifyJobCompletion(
                eq(jobId), 
                eq("FAILED"), 
                eq(0), 
                contains("Job execution failed")
        );
    }
}
