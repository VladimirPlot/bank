import gigabank.accountmanagement.service.category.CategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CategoryServiceTest {
    private CategoryService categoryService;

    @BeforeEach
    void setUp() {
        categoryService = new CategoryService();
    }

    @Test
    void categoryShouldBeCreated() {
        var c = categoryService.getOrCreateCategory("  Спорт  ");
        assertEquals("Спорт", c.getName());
        assertTrue(categoryService.checkCategory("спорт"));
    }

    @Test
    void exceptionWhenCreatingAnEmptyCategory() {
        assertThrows(IllegalArgumentException.class, () -> categoryService.getOrCreateCategory(""));
        assertThrows(IllegalArgumentException.class, () -> categoryService.getOrCreateCategory(null));
    }

    @Test
    void checkingExistenceCategory() {
        assertTrue(categoryService.checkCategory("Развлечения"));
        assertTrue(categoryService.checkCategory("Здоровье"));
        int before = categoryService.getCategories().size();
        categoryService.getOrCreateCategory("Здоровье");
        int after = categoryService.getCategories().size();
        assertEquals(before, after);
    }
}