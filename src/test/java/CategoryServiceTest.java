import gigabank.accountmanagement.service.CategoryService;
import org.junit.Assert;
import org.junit.Test;

public class CategoryServiceTest {
    CategoryService categoryService = new CategoryService();

    @Test
    public void categoryShouldBeCreated() {
        categoryService.getOrCreateCategory("Развлечения");
        Assert.assertEquals("Развлечения", categoryService.getOrCreateCategory("Развлечения").getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void exceptionWhenCreatingAnEmptyCategory() {
        categoryService.getOrCreateCategory("");
    }

    @Test
    public void checkingExistenceCategory() {
        categoryService.getOrCreateCategory("Развлечения");
        categoryService.getOrCreateCategory("Здоровье");
        Assert.assertEquals(2, categoryService.getCategories().size());
    }
}