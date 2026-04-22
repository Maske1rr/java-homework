package com.flame.flame;

public class LinearVariation implements Variation {
    @Override
    public Point apply(double x, double y) {
        return new Point(x, y);
    }
}
