import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

public class JunitTests {

    @BeforeEach
    public void setUp() {
        System.out.println("Запуск теста JUnit...");
    }

    @Test
    public void testFactorial() {
        assertEquals(120, Programs.factorial(5));
        assertEquals(1, Programs.factorial(0));
        assertThrows(IllegalArgumentException.class, () -> Programs.factorial(-1));
    }

    @Test
    public void testTriangleArea() {
        assertEquals(6.0, Programs.triangleArea(3, 4, 5), 0.0001);
        assertThrows(IllegalArgumentException.class, () -> Programs.triangleArea(1, 2, 10));
    }

    @Test
    public void testCalculator() {
        assertEquals(5, Programs.calculate(2, 3, "+"));
        assertEquals(-1, Programs.calculate(2, 3, "-"));
        assertEquals(6, Programs.calculate(2, 3, "*"));
        assertEquals(2, Programs.calculate(6, 3, "/"));
        assertThrows(ArithmeticException.class, () -> Programs.calculate(5, 0, "/"));
    }

    @Test
    public void testCompare() {
        assertEquals("a > b", Programs.compare(5, 3));
        assertEquals("a < b", Programs.compare(2, 8));
        assertEquals("a == b", Programs.compare(4, 4));
    }
}