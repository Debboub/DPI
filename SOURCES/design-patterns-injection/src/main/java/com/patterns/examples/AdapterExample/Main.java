package com.patterns.examples.AdapterExample;

import com.patterns.injectors.AdapterInjector;

public class Main {

    public static void main(String[] args) {
        AdapterInjector.init("com.patterns.examples.AdapterExample");

        PaymentProcessor processor = AdapterInjector.getAdapter(PaymentProcessor.class);
        processor.processPayment(150.0);

        NewCalculator calculator = AdapterInjector.getAdapter(NewCalculator.class);

        System.out.println("Addition: " + calculator.add(5, 3)); // 8.0 (converted to double)
        System.out.println("Multiplication: " + calculator.multiply(4, 2)); // 8.0 (converted to double)
        System.out.println("Subtraction: " + calculator.subtract(10, 7)); // 3 (unchanged)
        System.out.println("Division: " + calculator.divide(10, 2)); // 5.0 (unchanged)
    }
}
