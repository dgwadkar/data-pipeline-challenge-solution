package cloud.celonis.data.pipeline.challenge.orchestrator.messaging;

import cloud.celonis.data.pipeline.challenge.orchestrator.config.RabbitMQConfig;
import cloud.celonis.data.pipeline.challenge.orchestrator.service.JobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobCompletionListener {
    
    private final JobService jobService;
    
    @RabbitListener(queues = RabbitMQConfig.JOB_COMPLETION_QUEUE)
    public void handleJobCompletion(JobCompletionMessage message) {
        try {
            log.info("Received job completion message for job ID: {} with status: {}", 
                    message.getJobId(), message.getStatus());
            
            jobService.updateJobStatus(
                    message.getJobId(),
                    message.getStatus(),
                    message.getErrorMessage()
            );
            
            log.info("Job completion processed successfully for job ID: {}", message.getJobId());
        } catch (Exception e) {
            log.error("Failed to process job completion for job ID: {}", message.getJobId(), e);
            // In a production system, you might want to send this to a dead letter queue
            throw e;
        }
    }
}
