package com.ticketyard.gate;

public enum ScanOutcome {
    ACCEPTED,
    CHECK_ID,
    ALREADY_USED,
    REENTRY_LIMIT,
    INVALID
}
