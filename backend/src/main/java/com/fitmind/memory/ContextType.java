package com.fitmind.memory;

/**
 * Defines the retrieval context — what the Agent needs memory for right now.
 *
 * Each context prescribes a different slice of memory:
 * - DAILY_REVIEW: Full 7-day trend + today's state + active risks
 * - PLANNING: Profile + effective strategies + recent completion rate
 * - CHAT: Recent episodes + current state + preferences
 * - SAFETY_CHECK: Risk flags + profile constraints
 * - INSIGHT: Behavioral patterns + strategy outcomes + long trends
 */
public enum ContextType {
    DAILY_REVIEW,
    PLANNING,
    CHAT,
    SAFETY_CHECK,
    INSIGHT
}
