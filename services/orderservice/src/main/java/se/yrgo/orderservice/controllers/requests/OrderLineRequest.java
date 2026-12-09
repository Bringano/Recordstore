package se.yrgo.orderservice.controllers.requests;

public record OrderLineRequest(
                Long productId,
                Long stockItemId,
                int quantity) {
}
