package com.spotify.clone.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

import org.springframework.stereotype.Service;

import com.spotify.clone.Security.StripeConfig;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;

@Service
public class PaymentService {

        private final StripeConfig stripeConfig;
        private static final Logger logger = Logger.getLogger(PaymentService.class.getName());

        public PaymentService(StripeConfig stripeConfig) {
                this.stripeConfig = stripeConfig;
        }

        public Map<String, String> createPaymentSession() throws StripeException {
                Stripe.apiKey = stripeConfig.getApiKey(); // Set API Key

                logger.info("Using Stripe API Key: " + stripeConfig.getApiKey());

                try {
                        SessionCreateParams params = SessionCreateParams.builder()
                                        .setMode(SessionCreateParams.Mode.SUBSCRIPTION) // Subscription Mode
                                        .setSuccessUrl("http://localhost:8081/payment/success")
                                        .setCancelUrl("http://localhost:8081/payment/cancel")
                                        .addLineItem(
                                                        SessionCreateParams.LineItem.builder()
                                                                        .setQuantity(1L)
                                                                        .setPriceData(
                                                                                        SessionCreateParams.LineItem.PriceData
                                                                                                        .builder()
                                                                                                        .setCurrency("usd")
                                                                                                        .setRecurring( // 💡
                                                                                                                       // Recurring
                                                                                                                       // Price
                                                                                                                       // Required!
                                                                                                                        SessionCreateParams.LineItem.PriceData.Recurring
                                                                                                                                        .builder()
                                                                                                                                        .setInterval(SessionCreateParams.LineItem.PriceData.Recurring.Interval.MONTH)
                                                                                                                                        .build())
                                                                                                        .setUnitAmount(999L) // 9.99
                                                                                                                             // USD
                                                                                                                             // per
                                                                                                                             // month
                                                                                                        .setProductData(
                                                                                                                        SessionCreateParams.LineItem.PriceData.ProductData
                                                                                                                                        .builder()
                                                                                                                                        .setName("Premium Subscription")
                                                                                                                                        .build())
                                                                                                        .build())
                                                                        .build())
                                        .build();

                        Session session = Session.create(params);

                        Map<String, String> response = new HashMap<>();
                        response.put("sessionId", session.getId());
                        response.put("url", session.getUrl());

                        logger.info("Stripe Session Created: " + session.getId());

                        return response;
                } catch (StripeException e) {
                        logger.severe("Stripe Error: " + e.getMessage());
                        throw e;
                }
        }

}
