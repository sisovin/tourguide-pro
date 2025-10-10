package com.tourguidepro.backend.payments

import com.stripe.Stripe
import com.stripe.model.PaymentIntent
import com.stripe.param.PaymentIntentCreateParams

class StripeService(private val secretKey: String) {

    init {
        Stripe.apiKey = secretKey
    }

    fun createPaymentIntent(amount: Long, currency: String = "usd"): PaymentIntent {
        val params = PaymentIntentCreateParams.builder()
            .setAmount(amount)
            .setCurrency(currency)
            .setAutomaticPaymentMethods(
                PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                    .setEnabled(true)
                    .build()
            )
            .build()

        return PaymentIntent.create(params)
    }

    fun confirmPaymentIntent(paymentIntentId: String): PaymentIntent {
        val paymentIntent = PaymentIntent.retrieve(paymentIntentId)
        return paymentIntent.confirm()
    }

    fun getPaymentIntent(paymentIntentId: String): PaymentIntent {
        return PaymentIntent.retrieve(paymentIntentId)
    }
}
