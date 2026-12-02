package com.jobpulse.dto.message;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobDispatchMessage {
  private Long jobId;
  private String dispatchId;
  private LocalDateTime scheduledAt;
}
