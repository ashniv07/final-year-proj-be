package com.busapp.bus_app.controller;

import com.phonepe.sdk.pg.Env;
import com.phonepe.sdk.pg.payments.v2.StandardCheckoutClient;
import com.phonepe.sdk.pg.payments.v2.models.request.StandardCheckoutPayRequest;
import com.phonepe.sdk.pg.payments.v2.models.response.StandardCheckoutPayResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class PaymentController {

    private final StandardCheckoutClient client;

    public PaymentController() {
        client = StandardCheckoutClient.getInstance(
                "TEST-M226XCSSM67E7_25041",
                "ZWIzMmZkMzgtN2I5ZS00Y2U4LThiMjAtZGViN2UwYzYzNmUy",
                1,
                Env.SANDBOX // or Env.PRODUCTION
        );
    }

    @PostMapping("/pay")
    public String initiatePayment(@RequestBody long amount) {
        try {
            String merchantOrderId = UUID.randomUUID()
                    .toString();
            System.out.println(amount);
            String redirectUrl = "myapp://payment-success?txnId=" + merchantOrderId;

            StandardCheckoutPayRequest standardCheckoutPayRequest = StandardCheckoutPayRequest.builder()
                    .merchantOrderId(merchantOrderId)
                    .amount(amount * 100)
                    .redirectUrl(redirectUrl)
                    .build();

            StandardCheckoutPayResponse standardCheckoutPayResponse = client.pay(standardCheckoutPayRequest);
            String checkoutPageUrl = standardCheckoutPayResponse.getRedirectUrl();

            return checkoutPageUrl;

        } catch (Exception e) {
            e.printStackTrace();
            return "Payment initiation failed: " + e.getMessage();
        }
    }
}