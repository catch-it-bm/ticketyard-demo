package com.ticketyard.gate;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

@Component
public class ScanLog {

    private static final ZoneId ZONE = ZoneId.of("Europe/Brussels");
    private final List<ScanRecord> records = new CopyOnWriteArrayList<>();

    public void add(ScanRecord record) {
        records.add(record);
    }

    public Optional<ScanRecord> firstIn(String barcode) {
        return records.stream()
                .filter(r -> r.barcode().equals(barcode) && r.direction() == ScanRecord.Direction.IN)
                .findFirst();
    }

    public Optional<ScanRecord> last(String barcode) {
        ScanRecord last = null;
        for (ScanRecord r : records) {
            if (r.barcode().equals(barcode)) {
                last = r;
            }
        }
        return Optional.ofNullable(last);
    }

    public long entriesOn(String barcode, Instant now) {
        LocalDate day = now.atZone(ZONE).toLocalDate();
        return records.stream()
                .filter(r -> r.barcode().equals(barcode) && r.direction() == ScanRecord.Direction.IN)
                .filter(r -> r.at().atZone(ZONE).toLocalDate().equals(day))
                .count();
    }
}
