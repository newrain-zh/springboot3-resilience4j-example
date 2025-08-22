package com.example.resilience4jdemo.controller;

import com.example.resilience4jdemo.service.PaymentServiceWithCircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

/**
 * 支付控制器，提供API接口
 */
@RestController
@RequestMapping("/payments")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    private final PaymentServiceWithCircuitBreaker paymentService;

    private final CircuitBreakerRegistry circuitBreakerRegistry;

    public PaymentController(PaymentServiceWithCircuitBreaker paymentService, CircuitBreakerRegistry circuitBreakerRegistry) {
        this.paymentService         = paymentService;
        this.circuitBreakerRegistry = circuitBreakerRegistry;
    }

    /**
     * 处理支付请求
     */
    @PostMapping("/process/{orderId}")
//    @CircuitBreaker(name = "payment", fallbackMethod = "processPaymentFallback")
    public String processPayment(@PathVariable String orderId) {
        return paymentService.processPayment(orderId);
    }

    /**
     * 手动控制支付成功/失败的接口
     */
    @PostMapping("/controlled/{orderId}")
//    @CircuitBreaker(name = "payment", fallbackMethod = "processPaymentFallback")
    public String controlledPayment(@PathVariable String orderId, @RequestParam boolean shouldFail) {
        return paymentService.controlledPayment(orderId, shouldFail);
    }

    /**
     * 获取当前熔断状态
     */
    @GetMapping("/circuit-state")
    public String getCircuitState() {
        io.github.resilience4j.circuitbreaker.CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("payment");
        return "当前熔断状态: " + circuitBreaker.getState().name() + "\n" + "失败率:" + circuitBreaker.getMetrics().getFailureRate();
    }

    /**
     * 获取失败计数
     */
    @GetMapping("/fail-count")
    public String getFailCount() {
        return "失败计数: " + paymentService.getFailCounter();
    }

    /**
     * 重置失败计数
     */
    @PostMapping("/reset-fail-count")
    public String resetFailCount() {
        paymentService.resetFailCounter();
        return "失败计数已重置";
    }

    /**
     * 降级处理方法
     * 注意: 参数和返回值类型必须与原方法一致，最后可以添加一个Exception参数
     */
    public String processPaymentFallback(String orderId, Exception e) {
        log.info("走入降级逻辑");
        return "订单 [" + orderId + "] 支付请求暂时无法处理，请稍后重试。原因: " + e.getMessage();
    }

    /**
     * 针对controlledPayment方法的降级处理
     * 方法参数需要与原方法匹配
     */
    public String processPaymentFallback(String orderId, boolean shouldFail, Exception e) {
        log.info("走入降级逻辑");
        return "订单 [" + orderId + "] 支付请求暂时无法处理，请稍后重试。原因: " + e.getMessage();
    }
}