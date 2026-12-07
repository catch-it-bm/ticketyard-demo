package com.ticketyard.gate;

import java.time.Instant;

public record ScanRecord(String barcode, String eventId, String gateId, Direction direction, Instant at) {

    public enum Direction { IN, OUT }
}
