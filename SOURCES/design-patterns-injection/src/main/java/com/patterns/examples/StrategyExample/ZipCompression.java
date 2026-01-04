package com.patterns.examples.StrategyExample;
import com.patterns.annotations.Strategy;

@Strategy(value = "zip", target = MyStrategy.class)
public class ZipCompression implements MyStrategy {

    private  int compressionLevel;

    public ZipCompression(int compressionLevel) {
        this.compressionLevel = compressionLevel;
    }

    public ZipCompression(){

    }

    @Override
    public void compress(String file) {
        System.out.println("ZIP compression applied to " + file + " with level " + compressionLevel);
    }
}
