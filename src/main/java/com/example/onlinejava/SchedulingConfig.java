package com.example.onlinejava;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Enables {@code @Scheduled} background jobs: the hourly purge of unclaimed
 * attachments ({@code OrphanAttachmentCleanup}) and the sandbox reaper that
 * removes leftover containers and temp directories
 * ({@code SandboxReaperService}).
 */
@Configuration(proxyBeanMethods = false)
@EnableScheduling
public class SchedulingConfig {
}
