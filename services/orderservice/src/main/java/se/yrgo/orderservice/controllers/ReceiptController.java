package se.yrgo.orderservice.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import se.yrgo.orderservice.domain.receipts.dto.ReceiptDto;
import se.yrgo.orderservice.services.receipts.ReceiptService;

@RestController
@RequestMapping("/api/receipts")
public class ReceiptController {
    private final ReceiptService receiptService;

    public ReceiptController(ReceiptService receiptService) {
        this.receiptService = receiptService;
    }

    @PostMapping("/{orderNumber}")
    public ResponseEntity<ReceiptDto> createReceipt(
            @PathVariable String orderNumber,
            @AuthenticationPrincipal Jwt jwt,
            Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(receiptService.createReceipt(
                orderNumber, Long.valueOf(jwt.getSubject()), OrderController.isAdmin(auth)));
    }

    @GetMapping("/my")
    public ResponseEntity<List<ReceiptDto>> getMyReceipts(@AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(receiptService.getReceiptsByUser(userId));
    }

    @GetMapping("/{orderNumber}")
    public ResponseEntity<ReceiptDto> getReceipt(
            @PathVariable String orderNumber,
            @AuthenticationPrincipal Jwt jwt,
            Authentication auth) {
        return ResponseEntity.ok(receiptService.getReceiptByOrderNumber(
                orderNumber, Long.valueOf(jwt.getSubject()), OrderController.isAdmin(auth)));
    }
}
