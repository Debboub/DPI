package com.patterns.examples.SingletonExample;
import com.patterns.injectors.SingletonInjector;

public class Main {
    public static void main(String[] args) {

        //ServiceB serviceB=new ServiceB();//we cant private constructor !!!

        SingletonInjector.init("com.patterns.examples.SingletonExample");

        ServiceB serviceB = SingletonInjector.getInstance(ServiceB.class);
        serviceB.execute(); // Automatic injection of ServiceA
        System.out.println("------------------------------ ");

        ServiceB serviceB1 = SingletonInjector.getInstance(ServiceB.class);
        ServiceB serviceB2 = SingletonInjector.getInstance(ServiceB.class);
        // Check if ServiceA is the same in both instances of ServiceB
        System.out.println("Instance of ServiceA in serviceB1: " + serviceB1.getServiceA().getInstanceId());
        System.out.println("Instance of ServiceA in serviceB2: " + serviceB2.getServiceA().getInstanceId());

        System.out.println("------------------------------ ");
        // Test instance of ServiceB
        System.out.println("Test instance of ServiceB: " + (serviceB1 == serviceB2));

        System.out.println("------------------------------ ");
        // Test resetInstance() method
        SingletonInjector.resetInstance(ServiceB.class);
        // New instance after resetInstance() method

        ServiceB serviceB3 = SingletonInjector.getInstance(ServiceB.class);
        System.out.println("Test old instances after resetInstance() method: " + (serviceB1 == serviceB2));
        System.out.println("Test with new instance after resetInstance() method: " + (serviceB1 == serviceB3));

    }
}
