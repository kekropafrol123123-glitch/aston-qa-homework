public class Programs {
    public static long factorial(int n) {
        if (n < 0) throw new IllegalArgumentException("Число не может быть отрицательным");
        long result = 1;
        for (int i = 1; i <= n; i++) {
            result *= i;
        }
        return result;
    }

    public static double triangleArea(double a, double b, double c) {
        if (a + b <= c || a + c <= b || b + c <= a) {
            throw new IllegalArgumentException("Треугольник с такими сторонами не существует");
        }
        double p = (a + b + c) / 2;
        return Math.sqrt(p * (p - a) * (p - b) * (p - c));
    }

    public static int calculate(int a, int b, String operation) {
        switch (operation) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/":
                if (b == 0) throw new ArithmeticException("Деление на ноль!");
                return a / b;
            default: throw new IllegalArgumentException("Неизвестная операция");
        }
    }

    public static String compare(int a, int b) {
        if (a > b) return "a > b";
        if (a < b) return "a < b";
        return "a == b";
    }
}