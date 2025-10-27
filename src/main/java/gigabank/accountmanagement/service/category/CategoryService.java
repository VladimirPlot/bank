package gigabank.accountmanagement.service.category;

import gigabank.accountmanagement.entity.Category;

import java.util.*;

public class CategoryService {

    private final Map<String, Category> categoriesByNormalizedName = new HashMap<>();

    public CategoryService(List<String> defaultCategories) {
        if (defaultCategories != null) {
            defaultCategories.forEach(this::getOrCreateCategory);
        }
    }

    public CategoryService() {
        this(List.of(
                "Пополнения",
                "Списания",
                "Переводы",
                "Продукты",
                "Такси",
                "Кафе и рестораны",
                "Здоровье",
                "Развлечения",
                "Разное"
        ));
    }

    private static String toNormalizedKey(String categoryName) {
        return categoryName == null ? null : categoryName.trim().toLowerCase(Locale.ROOT);
    }

    public void requireValidName(String categoryName) {
        if (categoryName == null || categoryName.isBlank()) {
            throw new IllegalArgumentException("Категория не может быть пустой");
        }
    }

    public String normalize(String categoryName) {
        requireValidName(categoryName);
        return categoryName.trim();
    }

    public boolean checkCategory(String categoryName) {
        String normalizedKey = toNormalizedKey(categoryName);
        return normalizedKey != null && categoriesByNormalizedName.containsKey(normalizedKey);
    }

    public Category getOrCreateCategory(String categoryName) {
        requireValidName(categoryName);
        String normalizedKey = toNormalizedKey(categoryName);
        return categoriesByNormalizedName.computeIfAbsent(
                normalizedKey,
                key -> new Category(normalize(categoryName))
        );
    }

    public List<Category> getCategories() {
        return new ArrayList<>(categoriesByNormalizedName.values());
    }
}