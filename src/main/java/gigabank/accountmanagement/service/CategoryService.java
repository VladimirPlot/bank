package gigabank.accountmanagement.service;

import gigabank.accountmanagement.entity.Category;

import java.util.*;

public class CategoryService {

    private final Map<String, Category> categoriesByName = new HashMap<>();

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
                "Развлечения"
        ));
    }

    private static String key(String name) {
        return name == null ? null : name.trim().toLowerCase(Locale.ROOT);
    }

    public void requireValidName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Категория не может быть пустой");
        }
    }

    public String normalize(String name) {
        requireValidName(name);
        return name.trim();
    }

    public boolean checkCategory(String name) {
        String k = key(name);
        return k != null && categoriesByName.containsKey(k);
    }

    public Category getOrCreateCategory(String name) {
        requireValidName(name);
        String k = key(name);
        return categoriesByName.computeIfAbsent(k, kk -> new Category(normalize(name)));
    }

    public List<Category> getCategories() {
        return new ArrayList<>(categoriesByName.values());
    }
}