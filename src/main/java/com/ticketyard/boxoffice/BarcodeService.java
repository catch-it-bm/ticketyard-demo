package com.ticketyard.boxoffice;

import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

/**
 * Issues barcodes and keeps the list of barcodes that Gate must refuse.
 */
@Service
public class BarcodeService {

    private final SecureRandom random = new SecureRandom();
    private final Set<String> revoked = ConcurrentHashMap.newKeySet();

    public String issue() {
        byte[] bytes = new byte[10];
        random.nextBytes(bytes);
        return "TY" + HexFormat.of().formatHex(bytes).toUpperCase();
    }

    public void revoke(String barcode) {
        revoked.add(barcode);
    }

    public boolean isRevoked(String barcode) {
        return revoked.contains(barcode);
    }
}
