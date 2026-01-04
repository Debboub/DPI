package com.patterns.examples.AdapterExample;

public  class PayPal implements PayPalinterface{
    public void sendMoney(double amount) {
        System.out.println("PayPal payment of " + amount + "€");
    }
}
