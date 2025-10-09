package gigabank.accountmanagement.service;

import gigabank.accountmanagement.entity.Category;

import java.util.*;

public class CategoryService {
    private final Map<String, Category> categoriesByName = new HashMap<>();

    public List<Category> getCategories() {
        return categoriesByName.values().stream().toList();
    }

    //учебный вариант, что бы при создании DEPOSIT/TRANSFER/WITHDRAWAL/PAYMENT категории создавались автоматически
    public Category getOrCreateCategory(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название категории не может быть пустым");
        }
        String categoryName = name.trim().toLowerCase();

        return categoriesByName.computeIfAbsent(categoryName, k -> new Category(name.trim()));
    }

    private static String norm(String s) {
        return s == null ? null : s.trim().toLowerCase();
    }

    //учебный вариант для работы AnalyticsService.class
    public boolean checkCategory(String category) {
        String key = norm(category);
        return key != null && categoriesByName.containsKey(key);
    }

    public  boolean checkCategory(Set<String> categories) {
        if (categories == null || categories.isEmpty()) return false;
        for (String category : categories) {
            String key = norm(category);
            if(key != null && categoriesByName.containsKey(key)) {
                return true;
            }
        }
        return false;
    }
}
