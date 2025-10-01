package cloud.celonis.data.pipeline.challenge.worker.messaging;

import cloud.celonis.data.pipeline.challenge.worker.config.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobCompletionNotifier {
    
    private final RabbitTemplate rabbitTemplate;
    
    public void notifyJobCompletion(Long jobId, String status, Integer totalLogsCreated, String errorMessage) {
        try {
            log.info("Sending job completion notification for job ID: {} with status: {}", jobId, status);
            
            JobCompletionMessage message = JobCompletionMessage.builder()
                    .jobId(jobId)
                    .status(status)
                    .totalLogsCreated(totalLogsCreated)
                    .errorMessage(errorMessage)
                    .build();
            
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.JOB_COMPLETION_EXCHANGE,
                    RabbitMQConfig.JOB_COMPLETION_ROUTING_KEY,
                    message
            );
            
            log.info("Job completion notification sent successfully for job ID: {}", jobId);
        } catch (Exception e) {
            log.error("Failed to send job completion notification for job ID: {}", jobId, e);
            throw new RuntimeException("Failed to send job completion notification", e);
        }
    }
}
