package com.patterns.examples.SingletonExample;

import com.patterns.annotations.Singleton;

@Singleton
public class ServiceA {
    private final int instanceId;

    private ServiceA() {
        this.instanceId = System.identityHashCode(this); // Uses the unique memory address
    }

    public int getInstanceId() {
        return instanceId;
    }

    public void doSomething() {
        System.out.println("ServiceA is working! Instance ID: " + instanceId);
    }
}
