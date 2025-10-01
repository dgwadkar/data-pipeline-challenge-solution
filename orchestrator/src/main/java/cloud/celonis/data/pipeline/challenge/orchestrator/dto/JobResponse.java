package cloud.celonis.data.pipeline.challenge.orchestrator.dto;

import cloud.celonis.data.pipeline.challenge.orchestrator.persistence.JobStatus;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobResponse {
    
    private Long jobId;
    private JobStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String clientId;
    private Integer retryCount;
    private Integer maxRetries;
    private String errorMessage;
}
