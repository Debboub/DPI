package com.patterns.examples.SingletonExample;

import com.patterns.annotations.Singleton;

@Singleton
public class ServiceB {

    private final ServiceA serviceA;

    private ServiceB(ServiceA serviceA) {
        this.serviceA = serviceA;
    }

    public void execute() {
        System.out.println("ServiceB uses ServiceA with Instance ID: " + serviceA.getInstanceId());
    }

    public ServiceA getServiceA() {
        return serviceA;
    }
}
