package ExpressionCalculator;

public sealed interface Expr{
    double evaluate();

    public record Constant(double value) implements Expr{
        @Override
        public double evaluate(){
            return value;
        }
        @Override
        public String toString(){
            return Double.toString(value);
        }

    }
    public record Negate(Expr expr) implements Expr{
        @Override
        public double evaluate(){
            return -expr.evaluate();
        }

        @Override
        public String toString(){
            return "-(" + expr.toString() + ")";
        }

    }
    public record Exponent(Expr base, int power) implements Expr{
        @Override
        public double evaluate(){
            return Math.pow(base.evaluate(), power);
        }

        @Override
        public String toString(){
            return "(" + base.toString() + ")^" + power;
        }

    }
    public record Addition(Expr left, Expr right) implements Expr{
        @Override
        public double evaluate(){
            return left.evaluate() + right.evaluate();
        }

        @Override
        public String toString(){
            return "(" + left.toString() + " + " + right.toString() + ")";
        }

    }
    public record Multiplication(Expr left, Expr right) implements Expr{
        @Override
        public double evaluate(){
            return left.evaluate() * right.evaluate();
        }

        @Override
        public String toString(){
            return "(" + left.toString() + " * " + right.toString() + ")";
        }
    }
}
