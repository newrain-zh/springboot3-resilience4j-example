package com.example.resilience4jdemo.service;

import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;

import java.util.Random;

/**
 * 模拟支付服务，包含可能失败的调用
 */
@Service
public class PaymentService {

    private final Random random      = new Random();
    private       int    failCounter = 0;

    /**
     * 模拟支付处理，有一定概率失败
     */
    public String processPayment(String orderId) {
        // 模拟50%的失败率
        if (random.nextBoolean()) {
            failCounter++;
            throw new HttpServerErrorException(HttpStatusCode.valueOf(500), "支付处理失败: 连接超时或服务不可用");
        }
        return "订单 [" + orderId + "] 支付成功，交易已完成";
    }

    /**
     * 用于测试的方法，可以手动控制失败次数
     */
    public String controlledPayment(String orderId, boolean shouldFail) {
        if (shouldFail) {
            failCounter++;
            throw new HttpServerErrorException(HttpStatusCode.valueOf(500), "手动触发支付失败");
        }
        return "订单 [" + orderId + "] 支付成功，交易已完成";
    }

    public int getFailCounter() {
        return failCounter;
    }

    public void resetFailCounter() {
        failCounter = 0;
    }
}