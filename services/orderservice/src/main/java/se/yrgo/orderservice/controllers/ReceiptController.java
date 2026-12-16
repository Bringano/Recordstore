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

/**
 * REST endpoints for receipts under {@code /api/receipts}.
 * <p>
 * Customers can only see their own receipts, admins can see all.
 */
@RestController
@RequestMapping("/api/receipts")
public class ReceiptController {
    private final ReceiptService receiptService;

    /**
     * Creates the controller.
     *
     * @param receiptService the receipt service
     */
    public ReceiptController(ReceiptService receiptService) {
        this.receiptService = receiptService;
    }

    /**
     * Creates the receipt for a confirmed order and completes the order.
     *
     * @param orderNumber the order to create a receipt for
     * @param jwt         the logged in customer
     * @param auth        used to check if the user is admin
     * @return 201 with the created receipt
     */
    @PostMapping("/{orderNumber}")
    public ResponseEntity<ReceiptDto> createReceipt(
            @PathVariable String orderNumber,
            @AuthenticationPrincipal Jwt jwt,
            Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(receiptService.createReceipt(
                orderNumber, Long.valueOf(jwt.getSubject()), OrderController.isAdmin(auth)));
    }

    /**
     * Lists the logged in customer's receipts.
     *
     * @param jwt the logged in customer
     * @return 200 with the customer's receipts
     */
    @GetMapping("/my")
    public ResponseEntity<List<ReceiptDto>> getMyReceipts(@AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(receiptService.getReceiptsByUser(userId));
    }

    /**
     * Fetches the receipt for an order.
     *
     * @param orderNumber the order the receipt belongs to
     * @param jwt         the logged in customer
     * @param auth        used to check if the user is admin
     * @return 200 with the receipt
     */
    @GetMapping("/{orderNumber}")
    public ResponseEntity<ReceiptDto> getReceipt(
            @PathVariable String orderNumber,
            @AuthenticationPrincipal Jwt jwt,
            Authentication auth) {
        return ResponseEntity.ok(receiptService.getReceiptByOrderNumber(
                orderNumber, Long.valueOf(jwt.getSubject()), OrderController.isAdmin(auth)));
    }
}
