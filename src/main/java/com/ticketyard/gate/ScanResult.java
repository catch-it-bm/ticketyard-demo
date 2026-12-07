package com.ticketyard.gate;

import java.time.Instant;

/**
 * What the Gate scanner shows to the steward.
 */
public record ScanResult(ScanOutcome outcome, String message, Instant firstScanAt, String firstScanGate) {

    public static ScanResult of(ScanOutcome outcome, String message) {
        return new ScanResult(outcome, message, null, null);
    }
}
