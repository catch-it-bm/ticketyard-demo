package com.ticketyard.resale;

import com.ticketyard.boxoffice.Ticket;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/resale")
public class ResaleController {

    private final ResaleListingService listings;
    private final TransferService transfers;

    public ResaleController(ResaleListingService listings, TransferService transfers) {
        this.listings = listings;
        this.transfers = transfers;
    }

    public record ListRequest(String ticketId, String sellerAccountId, BigDecimal askingPrice) {
    }

    public record BuyRequest(String buyerAccountId) {
    }

    public record TransferRequest(String fromAccountId, String toAccountId) {
    }

    @PostMapping("/listings")
    public ResaleListing list(@RequestBody ListRequest request) {
        return listings.list(request.ticketId(), request.sellerAccountId(), request.askingPrice());
    }

    @PostMapping("/listings/{id}/buy")
    public ResaleListing buy(@PathVariable String id, @RequestBody BuyRequest request) {
        return listings.buy(id, request.buyerAccountId());
    }

    @PostMapping("/tickets/{id}/transfer")
    public Ticket transfer(@PathVariable String id, @RequestBody TransferRequest request) {
        return transfers.transfer(id, request.fromAccountId(), request.toAccountId());
    }
}
