/**
 * Root package of the OnlineJava application.
 *
 * <p>Contains the Spring Boot entry point, the thin, cross-cutting page
 * and login controllers that aren't specific to any one feature, and small
 * shared configuration ({@code ClockConfig}, {@code SchedulingConfig},
 * {@code Redirects}). Each feature has its own package:
 * <ul>
 *   <li>{@link com.example.onlinejava.sandbox}: code execution (RabbitMQ and
 *       Docker)</li>
 *   <li>{@link com.example.onlinejava.problem}: problem definitions, topics
 *       and the navbar model</li>
 *   <li>{@link com.example.onlinejava.security}: security filter chains and
 *       headers</li>
 *   <li>{@link com.example.onlinejava.user}: users and OAuth2 login</li>
 *   <li>{@link com.example.onlinejava.discussion}: per-problem threads</li>
 *   <li>{@link com.example.onlinejava.attachment}: screenshot uploads</li>
 *   <li>{@link com.example.onlinejava.ratelimit}: per-user rate limits</li>
 * </ul>
 */
package com.example.onlinejava;