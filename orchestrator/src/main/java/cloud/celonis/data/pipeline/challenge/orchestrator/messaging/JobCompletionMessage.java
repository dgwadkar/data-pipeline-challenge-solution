package cloud.celonis.data.pipeline.challenge.orchestrator.messaging;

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
public class JobCompletionMessage {
    
    private Long jobId;
    private JobStatus status;
    private LocalDateTime completedAt;
    private Integer totalLogsCreated;
    private String errorMessage;
}
