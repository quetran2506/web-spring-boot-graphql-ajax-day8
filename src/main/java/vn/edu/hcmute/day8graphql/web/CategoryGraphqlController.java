package vn.edu.hcmute.day8graphql.web;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import vn.edu.hcmute.day8graphql.dto.CategoryPage;
import vn.edu.hcmute.day8graphql.dto.CategoryView;
import vn.edu.hcmute.day8graphql.service.CategoryService;
import java.util.List;

@Controller
public class CategoryGraphqlController {
    private final CategoryService categories;

    public CategoryGraphqlController(CategoryService categories) { this.categories = categories; }

    @QueryMapping
    public CategoryPage categories(@Argument String keyword, @Argument Integer page, @Argument Integer size) {
        return categories.list(keyword, page, size);
    }

    @QueryMapping
    public List<CategoryView> allCategories() { return categories.all(); }

    @QueryMapping
    public CategoryView category(@Argument Long id) { return categories.get(id); }

    @MutationMapping
    public CategoryView createCategory(@Argument CategoryInput input) {
        return categories.create(input.name(), input.description(), input.icon());
    }

    @MutationMapping
    public CategoryView updateCategory(@Argument Long id, @Argument CategoryInput input) {
        return categories.update(id, input.name(), input.description(), input.icon());
    }

    @MutationMapping
    public boolean deleteCategory(@Argument Long id) { return categories.delete(id); }

    public record CategoryInput(String name, String description, String icon) { }
}
