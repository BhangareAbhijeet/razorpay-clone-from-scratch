package com.knk.RozarPayDummy.Payment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class PaymentDtos {
    public enum Method{
        UPI,NETBANKING,CARD,WALLET
    }
    public enum Scenario{
        SUCCESS,FAILURE,TIMEOUT,DELAYED_SUCCESS
    }

    public record Create(@NotBlank String orderId, @NotNull Method method, @NotNull Scenario scenario){}
}
