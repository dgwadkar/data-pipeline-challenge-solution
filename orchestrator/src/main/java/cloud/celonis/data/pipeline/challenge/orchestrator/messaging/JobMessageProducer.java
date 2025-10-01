package cloud.celonis.data.pipeline.challenge.orchestrator.messaging;

import cloud.celonis.data.pipeline.challenge.orchestrator.config.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobMessageProducer {
    
    private final RabbitTemplate rabbitTemplate;
    
    public void sendJobExecutionMessage(JobExecutionMessage message) {
        try {
            log.info("Sending job execution message for job ID: {}", message.getJobId());
            
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.JOB_EXECUTION_EXCHANGE,
                    RabbitMQConfig.JOB_EXECUTION_ROUTING_KEY,
                    message
            );
            
            log.info("Job execution message sent successfully for job ID: {}", message.getJobId());
        } catch (Exception e) {
            log.error("Failed to send job execution message for job ID: {}", message.getJobId(), e);
            throw new RuntimeException("Failed to send job execution message", e);
        }
    }
}
