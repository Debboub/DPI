package com.patterns.examples.StrategyExample;
import com.patterns.injectors.StrategyInjector;


public class Main {
    public static void main(String[] args) {

        StrategyInjector.init("com.patterns.examples.StrategyExample");

        MyStrategy strategy = StrategyInjector.getStrategy("rar", MyStrategy.class);
        strategy.compress("file.txt");

        MyStrategy zipStrategy2 = StrategyInjector.getStrategy("zip", MyStrategy.class);
        zipStrategy2.compress("document1.pdf");

        MyStrategy zipStrategy = StrategyInjector.getStrategy("zip", MyStrategy.class, (int)5);
        zipStrategy.compress("document2.pdf");


    }
}
