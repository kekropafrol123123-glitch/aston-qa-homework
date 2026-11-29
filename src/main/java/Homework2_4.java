public class Homework2_4 {
    public static void main(String[] args) {
        System.out.println("--- Задание 1 ---");
        Cat[] cats = {
                new Cat("Барсик"),
                new Cat("Мурзик"),
                new Cat("Рыжик")
        };
        Bowl bowl = new Bowl(15);

        for (Cat cat : cats) {
            cat.eat(bowl, 10);
        }

        for (Cat cat : cats) {
            System.out.println(cat.name + " сыт: " + cat.satiety);
        }
        System.out.println("Еды в миске осталось: " + bowl.food);

        bowl.addFood(20);
        System.out.println("Добавили еды. Теперь в миске: " + bowl.food);

        System.out.println("\n--- Задание 2 ---");
        Shape circle = new Circle(5, "Красный", "Черный");
        Shape rectangle = new Rectangle(4, 6, "Синий", "Зеленый");
        Shape triangle = new Triangle(3, 4, 5, "Желтый", "Красный");

        circle.printCharacteristics();
        rectangle.printCharacteristics();
        triangle.printCharacteristics();
    }
}

abstract class Animal {
    String name;

    public Animal(String name) {
        this.name = name;
    }

    public abstract void run(int distance);
    public abstract void swim(int distance);
}

class Dog extends Animal {
    public Dog(String name) {
        super(name);
    }

    @Override
    public void run(int distance) {
        if (distance <= 200) {
            System.out.println(name + " пробежал " + distance + " м.");
        } else {
            System.out.println(name + " не может пробежать " + distance + " м. (максимум 200)");
        }
    }

    @Override
    public void swim(int distance) {
        if (distance <= 10) {
            System.out.println(name + " проплыл " + distance + " м.");
        } else {
            System.out.println(name + " не может проплыть " + distance + " м. (максимум 10)");
        }
    }
}

class Cat extends Animal {
    boolean satiety = false;

    public Cat(String name) {
        super(name);
    }

    @Override
    public void run(int distance) {
        if (distance <= 500) {
            System.out.println(name + " пробежал " + distance + " м.");
        } else {
            System.out.println(name + " не может пробежать " + distance + " м. (максимум 500)");
        }
    }

    @Override
    public void swim(int distance) {
        System.out.println(name + " не умеет плавать.");
    }

    public void eat(Bowl bowl, int amount) {
        if (bowl.food >= amount) {
            bowl.food -= amount;
            satiety = true;
            System.out.println(name + " поел и теперь сыт.");
        } else {
            System.out.println(name + " не стал есть, в миске мало еды.");
        }
    }
}

class Bowl {
    int food;

    public Bowl(int food) {
        if (food > 0) {
            this.food = food;
        } else {
            this.food = 0;
        }
    }

    public void addFood(int amount) {
        if (amount > 0) {
            this.food += amount;
        }
    }
}

interface Shape {
    double getArea();
    double getPerimeter();
    String getFillColor();
    String getBorderColor();

    default void printCharacteristics() {
        System.out.printf("Фигура: %s | Площадь: %.2f | Периметр: %.2f | Заливка: %s | Граница: %s%n",
                this.getClass().getSimpleName(), getArea(), getPerimeter(), getFillColor(), getBorderColor());
    }
}

class Circle implements Shape {
    double radius;
    String fillColor;
    String borderColor;

    public Circle(double radius, String fillColor, String borderColor) {
        this.radius = radius;
        this.fillColor = fillColor;
        this.borderColor = borderColor;
    }

    public double getArea() { return Math.PI * radius * radius; }
    public double getPerimeter() { return 2 * Math.PI * radius; }
    public String getFillColor() { return fillColor; }
    public String getBorderColor() { return borderColor; }
}

class Rectangle implements Shape {
    double width;
    double height;
    String fillColor;
    String borderColor;

    public Rectangle(double width, double height, String fillColor, String borderColor) {
        this.width = width;
        this.height = height;
        this.fillColor = fillColor;
        this.borderColor = borderColor;
    }

    public double getArea() { return width * height; }
    public double getPerimeter() { return 2 * (width + height); }
    public String getFillColor() { return fillColor; }
    public String getBorderColor() { return borderColor; }
}

class Triangle implements Shape {
    double a, b, c;
    String fillColor;
    String borderColor;

    public Triangle(double a, double b, double c, String fillColor, String borderColor) {
        this.a = a;
        this.b = b;
        this.c = c;
        this.fillColor = fillColor;
        this.borderColor = borderColor;
    }

    public double getArea() {
        double p = getPerimeter() / 2;
        return Math.sqrt(p * (p - a) * (p - b) * (p - c));
    }

    public double getPerimeter() { return a + b + c; }
    public String getFillColor() { return fillColor; }
    public String getBorderColor() { return borderColor; }
}