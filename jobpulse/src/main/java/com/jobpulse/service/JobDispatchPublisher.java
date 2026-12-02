package com.jobpulse.service;

import com.jobpulse.config.RabbitConfig;
import com.jobpulse.dto.message.JobDispatchMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobDispatchPublisher {

  private final RabbitTemplate rabbitTemplate;

  public void publish(JobDispatchMessage message) {
    rabbitTemplate.convertAndSend(
        RabbitConfig.JOB_EXCHANGE, RabbitConfig.JOB_ROUTING_KEY, message);
    log.info("Dispatched job {} with dispatchId {}", message.getJobId(), message.getDispatchId());
  }
}
