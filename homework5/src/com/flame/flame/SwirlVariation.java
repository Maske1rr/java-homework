package com.flame.flame;

public class SwirlVariation implements Variation {
    @Override
    public Point apply(double x, double y) {
        double r2 = x * x + y * y;
        double r = Math.sqrt(r2);
        double phi = Math.atan2(y, x);
        double nx = r * Math.cos(phi + r);
        double ny = r * Math.sin(phi + r);
        return new Point(nx, ny);
    }
}
