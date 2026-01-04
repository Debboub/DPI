package com.patterns.examples.AdapterExample;

public class CalculatorAdapter {

    private OldCalculatorImpl oldCalculator = new OldCalculatorImpl();

    public double add(int a, int b) {
        return (double) oldCalculator.add(a, b);  // Explicit cast to double
    }

    public double multiply(int a, int b) {
       return (double) oldCalculator.multiply(a, b); // Explicit cast to double
    }


}

