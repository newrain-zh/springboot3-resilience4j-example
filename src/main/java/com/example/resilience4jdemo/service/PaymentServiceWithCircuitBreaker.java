package com.example.resilience4jdemo.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;

/**
 * 带有熔断机制的支付服务
 */
@Service
public class PaymentServiceWithCircuitBreaker {

    private final PaymentService paymentService;

    // 构造函数注入
    public PaymentServiceWithCircuitBreaker(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * 使用@CircuitBreaker注解实现熔断
     * name: 对应配置中的熔断实例名
     * fallbackMethod: 熔断或失败时的降级方法
     */
    @CircuitBreaker(name = "payment", fallbackMethod = "processPaymentFallback")
    public String processPayment(String orderId) {
        return paymentService.processPayment(orderId);
    }

    /**
     * 带有手动控制的支付方法
     */
    @CircuitBreaker(name = "payment", fallbackMethod = "controlledPaymentFallback")
    public String controlledPayment(String orderId, boolean shouldFail) {
        return paymentService.controlledPayment(orderId, shouldFail);
    }

    /**
     * 获取当前失败计数
     */
    public int getFailCounter() {
        return paymentService.getFailCounter();
    }

    /**
     * 重置失败计数
     */
    public void resetFailCounter() {
        paymentService.resetFailCounter();
    }

    /**
     * 降级处理方法
     * 注意: 参数和返回值类型必须与原方法一致，最后可以添加一个Exception参数
     */
    private String processPaymentFallback(String orderId, HttpServerErrorException e) {
        return "降级逻辑:订单 [" + orderId + "] 支付请求暂时无法处理，请稍后重试。原因: " + e.getMessage();
    }

    /**
     * 针对controlledPayment方法的降级处理
     * 方法参数需要与原方法匹配
     */
    private String controlledPaymentFallback(String orderId, boolean shouldFail, HttpServerErrorException e) {
        return "降级逻辑:订单 [" + orderId + "] 支付请求暂时无法处理，请稍后重试。原因: " + e.getMessage();
    }
}