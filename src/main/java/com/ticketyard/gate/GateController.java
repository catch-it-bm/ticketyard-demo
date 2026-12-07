package com.ticketyard.gate;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gate")
public class GateController {

    private final ScanService scans;

    public GateController(ScanService scans) {
        this.scans = scans;
    }

    public record ScanRequest(String barcode, String eventId, String gateId, boolean idChecked) {
    }

    @PostMapping("/scan-in")
    public ScanResult scanIn(@RequestBody ScanRequest request) {
        return scans.scanIn(request.barcode(), request.eventId(), request.gateId(), request.idChecked());
    }

    @PostMapping("/scan-out")
    public ScanResult scanOut(@RequestBody ScanRequest request) {
        return scans.scanOut(request.barcode(), request.eventId(), request.gateId());
    }
}
