package com.jobpulse.model;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobVersion {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    private Job job;
    private int version;
    private String payload;
    private String scheduleConfig;
    private UUID createedBy;
    private String changeType;
    private String changeNote;
    private Instant createdAt;
}
