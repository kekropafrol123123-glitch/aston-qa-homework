public class Homework2_5 {

    public static void main(String[] args) {
        System.out.println("--- Тест 1: Корректный массив ---");
        String[][] goodArray = {
                {"1", "2", "3", "4"},
                {"5", "6", "7", "8"},
                {"9", "10", "11", "12"},
                {"13", "14", "15", "16"}
        };

        try {
            int sum = sumArray(goodArray);
            System.out.println("Сумма всех элементов: " + sum);
        } catch (MyArraySizeException | MyArrayDataException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        System.out.println("\n--- Тест 2: Неверный размер массива ---");
        String[][] badSizeArray = {
                {"1", "2", "3"},
                {"4", "5", "6"}
        };

        try {
            sumArray(badSizeArray);
        } catch (MyArraySizeException | MyArrayDataException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        System.out.println("\n--- Тест 3: Неверные данные в ячейке ---");
        String[][] badDataArray = {
                {"1", "2", "3", "4"},
                {"5", "6", "Ошибка", "8"},
                {"9", "10", "11", "12"},
                {"13", "14", "15", "16"}
        };

        try {
            sumArray(badDataArray);
        } catch (MyArraySizeException | MyArrayDataException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        System.out.println("\n--- Задание 4: ArrayIndexOutOfBoundsException ---");
        int[] numbers = {10, 20, 30};
        try {
            System.out.println("Пытаемся получить 5-й элемент массива...");
            int result = numbers[4];
            System.out.println(result);
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("Поймано исключение: Выход за пределы массива! " + e.getMessage());
        }
    }

    public static int sumArray(String[][] array) throws MyArraySizeException, MyArrayDataException {
        if (array.length != 4) {
            throw new MyArraySizeException("Неверный размер массива. Ожидается 4 строки, получено: " + array.length);
        }
        for (int i = 0; i < array.length; i++) {
            if (array[i].length != 4) {
                throw new MyArraySizeException("Неверный размер массива. В строке " + i + " ожидается 4 столбца, получено: " + array[i].length);
            }
        }

        int sum = 0;
        for (int i = 0; i < array.length; i++) {
            for (int j = 0; j < array[i].length; j++) {
                try {
                    sum += Integer.parseInt(array[i][j]);
                } catch (NumberFormatException e) {
                    throw new MyArrayDataException(i, j, array[i][j]);
                }
            }
        }
        return sum;
    }
}