package com.flame.flame;

public class SphericalVariation implements Variation {
    @Override
    public Point apply(double x, double y) {
        double r2 = x * x + y * y;
        if (r2 == 0) return new Point(0, 0);
        return new Point(x / r2, y / r2);
    }
}
