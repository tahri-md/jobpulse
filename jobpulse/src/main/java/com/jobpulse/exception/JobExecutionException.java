package com.jobpulse.exception;

import com.jobpulse.model.JobFailureReason;

public abstract class JobExecutionException extends RuntimeException {

  private final JobFailureReason reason;

  protected JobExecutionException(JobFailureReason reason, String message) {
    super(message);
    this.reason = reason;
  }

  public JobFailureReason getReason() {
    return reason;
  }
}
