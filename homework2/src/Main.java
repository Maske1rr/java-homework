import ExpressionCalculator.*;
import DynamicArray.DynamicArray;

public class Main{
    public static void main(String[] args){
        System.out.print("введите команду (1 - калькулятор, 2 - динамический массив): ");
        java.util.Scanner scanner = new java.util.Scanner(System.in);
        String line = scanner.nextLine();
        scanner.close();
        if("1".equals(line)){
            Expr two = new Expr.Constant(2);
            Expr four = new Expr.Constant(4);
            Expr negOne = new Expr.Negate(new Expr.Constant(1));
            Expr sumTwoFour = new Expr.Addition(two, four);
            Expr mult = new Expr.Multiplication(sumTwoFour, negOne);
            Expr exp = new Expr.Exponent(mult, 2);
            Expr res = new Expr.Addition(exp, new Expr.Constant(1));
            System.out.println(res + " = " + res.evaluate());
        }
        else if("2".equals(line)){
            DynamicArray arr = new DynamicArray();
            arr.add(10);
            arr.add(20);
            arr.add(30);
            System.out.println("size=" + arr.size());
            System.out.println("get(1)=" + arr.get(1));
            arr.add(1, 15);
            System.out.println("after add at 1: get(1)=" + arr.get(1));
            arr.set(2, 25);
            System.out.print("elements: ");
            for(int i = 0; i < arr.size(); i++){
                System.out.print(arr.get(i));
                if (i + 1 < arr.size()){
                    System.out.print(", ");
                }
                else{
                    System.out.print("\n");
                }
            }
            arr.remove(0);
            System.out.println("after remove(0) size=" + arr.size());
        }
    }
}
