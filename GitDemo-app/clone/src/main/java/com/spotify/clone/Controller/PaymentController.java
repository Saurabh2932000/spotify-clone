package com.spotify.clone.Controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.spotify.clone.Service.PaymentService;
import com.stripe.exception.StripeException;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/create-session")
    public Map<String, String> createPaymentSession() throws StripeException {
        System.out.println("Received request to create a payment session");
        return paymentService.createPaymentSession();
    }

    @PostMapping("/success")
    public String markUserAsPremium(Authentication authentication) {
        String username = authentication.getName();
        System.out.println("User " + username + " marked as premium");

        return "You are now a premium user!";
    }
}
