package vn.edu.hcmute.day8graphql.web;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import vn.edu.hcmute.day8graphql.dto.ProductPage;
import vn.edu.hcmute.day8graphql.dto.ProductView;
import vn.edu.hcmute.day8graphql.service.ProductService;
import java.util.List;

@Controller
public class ProductGraphqlController {
    private final ProductService products;

    public ProductGraphqlController(ProductService products) { this.products = products; }

    @QueryMapping
    public ProductPage products(@Argument String keyword, @Argument Long categoryId,
                                @Argument Integer page, @Argument Integer size,
                                @Argument String sortBy, @Argument String direction) {
        return products.list(keyword, categoryId, page, size, sortBy, direction);
    }

    @QueryMapping
    public List<ProductView> homeProducts(@Argument Long categoryId) { return products.home(categoryId); }

    @QueryMapping
    public ProductView product(@Argument Long id) { return products.get(id); }

    @MutationMapping
    public ProductView createProduct(@Argument ProductInput input) {
        return products.create(input.name(), input.description(), input.price(), input.stock(), input.categoryId(), input.imageUrl());
    }

    @MutationMapping
    public ProductView updateProduct(@Argument Long id, @Argument ProductInput input) {
        return products.update(id, input.name(), input.description(), input.price(), input.stock(), input.categoryId(), input.imageUrl());
    }

    @MutationMapping
    public boolean deleteProduct(@Argument Long id) { return products.delete(id); }

    public record ProductInput(String name, String description, Double price, Integer stock, Long categoryId, String imageUrl) { }
}
