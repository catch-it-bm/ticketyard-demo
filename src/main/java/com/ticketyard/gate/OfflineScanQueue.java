package com.ticketyard.gate;

import java.time.Clock;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

/**
 * When a scanner loses its connection it keeps working from the last barcode list it synced.
 * Scans are queued and sent once the connection is back.
 */
@Component
public class OfflineScanQueue {

    private final Clock clock;
    private final Set<String> syncedBarcodes = new HashSet<>();
    private final List<ScanRecord> queued = new CopyOnWriteArrayList<>();

    public OfflineScanQueue(Clock clock) {
        this.clock = clock;
    }

    public synchronized void syncList(Set<String> barcodes) {
        syncedBarcodes.clear();
        syncedBarcodes.addAll(barcodes);
    }

    public synchronized ScanResult scanOffline(String barcode, String eventId, String gateId) {
        if (!syncedBarcodes.contains(barcode)) {
            return ScanResult.of(ScanOutcome.INVALID, "Invalid");
        }
        queued.add(new ScanRecord(barcode, eventId, gateId, ScanRecord.Direction.IN, clock.instant()));
        return ScanResult.of(ScanOutcome.ACCEPTED, "Welcome (offline)");
    }

    /**
     * Sends the queued scans to the central log. Barcodes that turn out to be used twice
     * are returned so they can be reported; the visitors are already inside.
     */
    public synchronized List<String> flush(ScanLog central) {
        List<String> duplicates = new ArrayList<>();
        for (ScanRecord record : queued) {
            if (central.firstIn(record.barcode()).isPresent()) {
                duplicates.add(record.barcode());
            }
            central.add(record);
        }
        queued.clear();
        return duplicates;
    }
}
