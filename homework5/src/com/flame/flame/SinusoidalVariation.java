package com.flame.flame;

public class SinusoidalVariation implements Variation {
    @Override
    public Point apply(double x, double y) {
        return new Point(Math.sin(x), Math.sin(y));
    }
}
