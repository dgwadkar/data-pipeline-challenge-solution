package cloud.celonis.data.pipeline.challenge.worker.messaging;

import cloud.celonis.data.pipeline.challenge.worker.config.RabbitMQConfig;
import cloud.celonis.data.pipeline.challenge.worker.service.JobExecutor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobExecutionListener {
    
    private final JobExecutor jobExecutor;
    
    @RabbitListener(queues = RabbitMQConfig.JOB_EXECUTION_QUEUE, concurrency = "1-3")
    public void executeJob(JobExecutionMessage message) {
        log.info("Received job execution message for job ID: {} and client: {}", 
                message.getJobId(), message.getClientId());
        
        try {
            // Execute the job asynchronously to avoid blocking the message listener
            jobExecutor.executeJob(message.getJobId(), message.getClientId());
            
        } catch (Exception e) {
            log.error("Failed to execute job ID: {}", message.getJobId(), e);
            // The JobExecutor will handle the error notification
        }
    }
}
