package com.jobpulse.service;

import com.jobpulse.config.RabbitConfig;
import com.jobpulse.dto.message.JobDispatchMessage;
import com.jobpulse.model.Job;
import com.jobpulse.model.Status;
import com.jobpulse.repository.JobRepository;
import java.time.Duration;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobExecutionWorker {

  private static final Duration LOCK_TTL = Duration.ofMinutes(5);

  private final JobRepository jobRepository;
  private final RedisTemplate<String, String> redisTemplate;
  private final JobService jobService;

  @RabbitListener(queues = RabbitConfig.JOB_QUEUE)
  public void onMessage(JobDispatchMessage message) {
    if (message == null || message.getJobId() == null) {
      log.warn("Received invalid job dispatch message");
      return;
    }

    Long jobId = message.getJobId();
    String lockKey = "job-lock:" + jobId;
    Boolean locked =
        redisTemplate.opsForValue().setIfAbsent(lockKey, message.getDispatchId(), LOCK_TTL);
    if (locked == null || !locked) {
      log.debug("Skipping job {} because lock is already held", jobId);
      return;
    }

    try {
      Optional<Job> optionalJob = jobRepository.findById(jobId);
      if (optionalJob.isEmpty()) {
        log.warn("Dispatched job {} not found", jobId);
        return;
      }

      Job job = optionalJob.get();
      if (job.getStatus() == Status.PAUSED
          || job.getStatus() == Status.FAILED
          || job.getStatus() == Status.SUCCESS
          || job.getStatus() == Status.RUNNING) {
        log.debug("Skipping job {} in status {}", jobId, job.getStatus());
        return;
      }

      jobService.executeDispatchedJob(jobId);
    } catch (Exception e) {
      log.error("Failed processing dispatched job {}: {}", jobId, e.getMessage(), e);
      throw e instanceof RuntimeException re ? re : new RuntimeException(e);
    } finally {
      redisTemplate.delete(lockKey);
    }
  }
}
