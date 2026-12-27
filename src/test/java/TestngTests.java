import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class TestngTests {

    @BeforeMethod
    public void setUp() {
        System.out.println("Запуск теста TestNG...");
    }

    @Test
    public void testFactorial() {
        Assert.assertEquals(Programs.factorial(5), 120);
        Assert.assertEquals(Programs.factorial(0), 1);
        Assert.assertThrows(IllegalArgumentException.class, () -> Programs.factorial(-1));
    }

    @Test
    public void testTriangleArea() {
        Assert.assertEquals(Programs.triangleArea(3, 4, 5), 6.0, 0.0001);
        Assert.assertThrows(IllegalArgumentException.class, () -> Programs.triangleArea(1, 2, 10));
    }

    @Test
    public void testCalculator() {
        Assert.assertEquals(Programs.calculate(2, 3, "+"), 5);
        Assert.assertEquals(Programs.calculate(6, 3, "/"), 2);
        Assert.assertThrows(ArithmeticException.class, () -> Programs.calculate(5, 0, "/"));
    }

    @Test
    public void testCompare() {
        Assert.assertEquals(Programs.compare(5, 3), "a > b");
        Assert.assertEquals(Programs.compare(4, 4), "a == b");
    }
}