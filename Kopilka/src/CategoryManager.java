import java.util.HashSet;
import java.util.Set;

public class CategoryManager {
    private Set<String> categories = new HashSet<>();

    public void addCategory(String category) {
        categories.add(category);
    }

    public boolean isValidCategory(String category) {
        return categories.contains(category);
    }

    public Set<String> getAllCategories() {
        return new HashSet<>(categories);
    }

    public void removeCategory(String category) {
        categories.remove(category);
    }
}