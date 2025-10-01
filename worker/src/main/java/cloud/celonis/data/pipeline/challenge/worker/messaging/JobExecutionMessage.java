package cloud.celonis.data.pipeline.challenge.worker.messaging;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobExecutionMessage {
    
    private Long jobId;
    private String clientId;
    private LocalDateTime createdAt;
    private Integer retryCount;
    private Integer maxRetries;
}
