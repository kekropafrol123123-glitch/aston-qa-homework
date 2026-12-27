import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PhoneBook {
    private Map<String, List<String>> book;

    public PhoneBook() {
        this.book = new HashMap<>();
    }

    public void add(String name, String phone) {
        if (!book.containsKey(name)) {
            book.put(name, new ArrayList<>());
        }
        book.get(name).add(phone);
    }

    public List<String> get(String name) {
        return book.getOrDefault(name, new ArrayList<>());
    }
}