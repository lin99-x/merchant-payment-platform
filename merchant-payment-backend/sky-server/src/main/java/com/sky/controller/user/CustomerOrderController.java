package com.sky.controller.user;

import com.sky.context.CustomerContext;
import com.sky.dto.OrderCheckoutDTO;
import com.sky.dto.OrderCreateDTO;
import com.sky.dto.OrderQueryDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@Slf4j
public class CustomerOrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    @Operation(summary = "Create a new order")
    public Result<OrderVO> createOrder(@RequestBody OrderCreateDTO orderCreateDTO) {
        log.info("Creating order: {}", orderCreateDTO);
        UUID customerId = CustomerContext.getCurrentCustomerId();
        orderCreateDTO.setCustomerId(customerId);
        OrderVO orderVO = orderService.createOrder(orderCreateDTO);
        return Result.success(orderVO);
    }

    @GetMapping
    @Operation(summary = "List customer orders")
    public Result<PageResult> getMyOrders(@ParameterObject OrderQueryDTO queryDTO) {
        UUID customerId = CustomerContext.getCurrentCustomerId();
        queryDTO.setCustomerId(customerId);
        PageResult pageResult = orderService.listOrders(queryDTO);
        return Result.success(pageResult);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order details")
    public Result<OrderVO> getMyOrder(@PathVariable UUID id) {
        UUID customerId = CustomerContext.getCurrentCustomerId();
        OrderVO orderVO = orderService.getOrderById(id);

        // Verify the order belongs to this customer
        if (orderVO == null || !orderVO.getCustomerId().equals(customerId)) {
            return Result.error("Order not found");
        }

        return Result.success(orderVO);
    }

    @PostMapping("/{id}/checkout")
    @Operation(summary = "Checkout an order")
    public Result<OrderVO> checkout(@PathVariable UUID id, @RequestBody OrderCheckoutDTO orderCheckoutDTO) {
        UUID customerId = CustomerContext.getCurrentCustomerId();
        OrderVO orderVO = orderService.getOrderById(id);

        if (orderVO == null || !orderVO.getCustomerId().equals(customerId)) {
            return Result.error("Order not found");
        }

        orderVO = orderService.checkout(id, orderCheckoutDTO);
        return Result.success(orderVO);
    }
}