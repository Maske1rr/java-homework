package com.flame.flame;

public class AffineTransform {
    public final double a, b, c, d, e, f;

    public AffineTransform(double a, double b, double c, double d, double e, double f) {
        this.a = a;
        this.b = b;
        this.c = c;
        this.d = d;
        this.e = e;
        this.f = f;
    }

    public Point apply(double x, double y) {
        double nx = a * x + b * y + c;
        double ny = d * x + e * y + f;
        return new Point(nx, ny);
    }
}