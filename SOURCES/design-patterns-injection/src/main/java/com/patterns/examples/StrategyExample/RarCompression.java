package com.patterns.examples.StrategyExample;
import com.patterns.annotations.Strategy;

@Strategy(value = "rar", target = MyStrategy.class)
public class RarCompression implements MyStrategy {
    //@Override
    public void compress(String file) {
        System.out.println("RAR compression applied to " + file);
    }
}
