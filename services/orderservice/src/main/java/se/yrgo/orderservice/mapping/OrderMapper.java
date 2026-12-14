package se.yrgo.orderservice.mapping;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import se.yrgo.orderservice.controllers.requests.CreateOrderRequest;
import se.yrgo.orderservice.controllers.requests.OrderLineRequest;
import se.yrgo.orderservice.domain.orders.Order;
import se.yrgo.orderservice.domain.orders.OrderLine;
import se.yrgo.orderservice.domain.orders.dto.OrderDto;
import se.yrgo.orderservice.domain.orders.dto.OrderLineDto;
import se.yrgo.orderservice.services.orders.dto.CreateOrderDto;
import se.yrgo.orderservice.services.orders.dto.CreateOrderLineDto;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface OrderMapper {

    default CreateOrderDto toDto(CreateOrderRequest request, Long userId) {
        if (request == null || request.lines() == null || request.lines().isEmpty()) {
            throw new IllegalArgumentException("An order must have at least one line");
        }
        return toCreateOrderDto(request, userId);
    }

    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "lines", source = "request.lines")
    CreateOrderDto toCreateOrderDto(CreateOrderRequest request, Long userId);

    CreateOrderLineDto toDto(OrderLineRequest line);

    OrderDto toDto(Order order);

    OrderLineDto toDto(OrderLine line);

    default Instant toInstant(LocalDateTime time) {
        return time == null ? null : time.atZone(ZoneId.systemDefault()).toInstant();
    }
}
