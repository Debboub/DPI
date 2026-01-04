package com.patterns.examples.AdapterExample;


public class OldCalculatorImpl implements OldCalculator {
    public int add(int a, int b) { return a + b; }  //No change since only CalculatorAdapter is used.
    public int multiply(int a, int b) { return a * b; } //No change since only CalculatorAdapter is used.
    public int subtract(int a, int b) { return a - b; }  //No change
    public double divide(int a, int b) {return (double) a / b; } // No change
}