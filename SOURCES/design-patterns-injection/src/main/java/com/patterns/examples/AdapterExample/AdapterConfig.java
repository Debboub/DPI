package com.patterns.examples.AdapterExample;


import com.patterns.annotations.Adapter;
import com.patterns.annotations.Adapters;

@Adapters({
        @Adapter(
                target = PaymentProcessor.class,
                sources = {PayPal.class},
                mappings = {"processPayment(double):PayPal.sendMoney(double)"}
        ),
        @Adapter(
                target = NewCalculator.class,
                sources = {CalculatorAdapter.class, OldCalculatorImpl.class},
                mappings = {
                        //"add(int,int):CalculatorAdapter.add(int,int)",// 8.0 (converted to double)
                        //"multiply(int,int):CalculatorAdapter.multiply(int,int)",// 8.0 (converted to double)
                        //"subtract(int,int):OldCalculatorImpl.subtract(int,int)", // 3 (unchanged)
                        // "divide(int,int):OldCalculatorImpl.divide(int,int)"// 5.0 (unchanged)
                })
})
public class AdapterConfig {}
