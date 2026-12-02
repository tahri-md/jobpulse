package com.jobpulse.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitConfig {

  public static final String JOB_EXCHANGE = "jobpulse.jobs.exchange";
  public static final String JOB_QUEUE = "jobpulse.jobs.execute";
  public static final String JOB_ROUTING_KEY = "job.execute";
  public static final String JOB_DLQ_EXCHANGE = "jobpulse.jobs.dlq.exchange";
  public static final String JOB_DLQ_QUEUE = "jobpulse.jobs.execute.dlq";
  public static final String JOB_DLQ_ROUTING_KEY = "job.execute.dlq";

  @Bean
  public Declarables jobTopology() {
    Queue jobQueue =
        QueueBuilder.durable(JOB_QUEUE)
            .withArgument("x-dead-letter-exchange", JOB_DLQ_EXCHANGE)
            .withArgument("x-dead-letter-routing-key", JOB_DLQ_ROUTING_KEY)
            .build();
    Queue dlq = QueueBuilder.durable(JOB_DLQ_QUEUE).build();
    DirectExchange exchange = new DirectExchange(JOB_EXCHANGE);
    DirectExchange dlqExchange = new DirectExchange(JOB_DLQ_EXCHANGE);

    Binding binding = BindingBuilder.bind(jobQueue).to(exchange).with(JOB_ROUTING_KEY);
    Binding dlqBinding = BindingBuilder.bind(dlq).to(dlqExchange).with(JOB_DLQ_ROUTING_KEY);

    return new Declarables(jobQueue, dlq, exchange, dlqExchange, binding, dlqBinding);
  }

  @Bean
  public MessageConverter messageConverter() {
    return new Jackson2JsonMessageConverter();
  }
}
