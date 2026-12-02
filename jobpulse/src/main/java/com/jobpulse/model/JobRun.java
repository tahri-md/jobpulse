package com.jobpulse.model;

import java.time.Instant;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class JobRun {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "job_id")
  private Job job;

  private JobVersion jobVersion;
  private TriggerType trigger;

  private LocalDateTime runTime;

  @Enumerated(EnumType.STRING)
  private Status status;

  private Instant scheduledAt;
  private Instant startedAt;
  private Instant finishedAt;
  private int durationMs;
  private int workerId;

  private String errorMessage;
  @Builder.Default
  private int retryAttempt = 0;
}
