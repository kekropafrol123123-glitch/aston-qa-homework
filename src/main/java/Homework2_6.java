import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Homework2_6 {

    public static void main(String[] args) {
        System.out.println("--- Задание 1: Студенты ---");

        Map<String, Integer> grades1 = new HashMap<>();
        grades1.put("Математика", 5);
        grades1.put("Физика", 4);

        Map<String, Integer> grades2 = new HashMap<>();
        grades2.put("Математика", 2);
        grades2.put("Физика", 3);

        Map<String, Integer> grades3 = new HashMap<>();
        grades3.put("Математика", 4);
        grades3.put("Физика", 4);

        List<Student> studentsList = new ArrayList<>();
        studentsList.add(new Student("Иванов", "Группа А", 1, grades1));
        studentsList.add(new Student("Петров", "Группа А", 1, grades2));
        studentsList.add(new Student("Сидоров", "Группа Б", 2, grades3));

        studentsList.removeIf(student -> student.getAverageGrade() < 3);

        for (Student student : studentsList) {
            if (student.getAverageGrade() >= 3) {
                student.promote();
            }
        }

        Set<Student> studentsSet = new HashSet<>(studentsList);

        System.out.println("Студенты 2 курса:");
        printStudents(studentsSet, 2);
        System.out.println("Студенты 3 курса:");
        printStudents(studentsSet, 3);


        System.out.println("\n--- Задание 2: Телефонный справочник ---");

        PhoneBook phoneBook = new PhoneBook();
        phoneBook.add("Иванов", "8-800-555-35-35");
        phoneBook.add("Иванов", "8-999-123-45-67");
        phoneBook.add("Петров", "8-911-222-33-44");

        System.out.println("Телефоны Иванова: " + phoneBook.get("Иванов"));
        System.out.println("Телефоны Петрова: " + phoneBook.get("Петров"));
        System.out.println("Телефоны Сидорова: " + phoneBook.get("Сидоров"));
    }

    public static void printStudents(Set<Student> students, int course) {
        for (Student student : students) {
            if (student.getCourse() == course) {
                System.out.println(student.getName());
            }
        }
    }
}