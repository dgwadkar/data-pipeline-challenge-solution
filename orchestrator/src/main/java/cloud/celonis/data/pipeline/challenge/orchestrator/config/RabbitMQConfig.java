package cloud.celonis.data.pipeline.challenge.orchestrator.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    
    public static final String JOB_EXECUTION_QUEUE = "job.execution.queue";
    public static final String JOB_COMPLETION_QUEUE = "job.completion.queue";
    public static final String JOB_EXECUTION_EXCHANGE = "job.execution.exchange";
    public static final String JOB_COMPLETION_EXCHANGE = "job.completion.exchange";
    public static final String JOB_EXECUTION_ROUTING_KEY = "job.execution";
    public static final String JOB_COMPLETION_ROUTING_KEY = "job.completion";
    
    @Bean
    public MessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        converter.setCreateMessageIds(true);
        return converter;
    }
    
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
    
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        factory.setConcurrentConsumers(1);
        factory.setMaxConcurrentConsumers(5);
        return factory;
    }
    
    // Job Execution Queue (Orchestrator -> Worker)
    @Bean
    public Queue jobExecutionQueue() {
        return QueueBuilder.durable(JOB_EXECUTION_QUEUE)
                .withArgument("x-max-priority", 10)
                .withArgument("x-message-ttl", 300000) // 5 minutes TTL
                .build();
    }
    
    @Bean
    public DirectExchange jobExecutionExchange() {
        return new DirectExchange(JOB_EXECUTION_EXCHANGE);
    }
    
    @Bean
    public Binding jobExecutionBinding() {
        return BindingBuilder
                .bind(jobExecutionQueue())
                .to(jobExecutionExchange())
                .with(JOB_EXECUTION_ROUTING_KEY);
    }
    
    // Job Completion Queue (Worker -> Orchestrator)
    @Bean
    public Queue jobCompletionQueue() {
        return QueueBuilder.durable(JOB_COMPLETION_QUEUE).build();
    }
    
    @Bean
    public DirectExchange jobCompletionExchange() {
        return new DirectExchange(JOB_COMPLETION_EXCHANGE);
    }
    
    @Bean
    public Binding jobCompletionBinding() {
        return BindingBuilder
                .bind(jobCompletionQueue())
                .to(jobCompletionExchange())
                .with(JOB_COMPLETION_ROUTING_KEY);
    }
}
