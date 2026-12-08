package vn.edu.hcmute.day8graphql.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hcmute.day8graphql.domain.Category;
import vn.edu.hcmute.day8graphql.domain.Product;
import vn.edu.hcmute.day8graphql.dto.ProductPage;
import vn.edu.hcmute.day8graphql.dto.ProductView;
import vn.edu.hcmute.day8graphql.repository.CategoryRepository;
import vn.edu.hcmute.day8graphql.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Service
public class ProductService {
    private static final Set<String> SORT_FIELDS = Set.of("name", "price", "stock", "createdAt");
    private final ProductRepository products;
    private final CategoryRepository categories;

    public ProductService(ProductRepository products, CategoryRepository categories) {
        this.products = products;
        this.categories = categories;
    }

    @Transactional(readOnly = true)
    public ProductPage list(String keyword, Long categoryId, Integer page, Integer size, String sortBy, String direction) {
        int currentPage = page == null ? 0 : page;
        int pageSize = size == null ? 8 : size;
        if (currentPage < 0 || pageSize < 1 || pageSize > 50) throw new IllegalArgumentException("Tham số phân trang không hợp lệ.");
        String field = sortBy != null && SORT_FIELDS.contains(sortBy) ? sortBy : "name";
        Sort.Direction order = "DESC".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(currentPage, pageSize, Sort.by(order, field));
        String query = keyword == null ? "" : keyword.trim();
        Page<Product> result;
        if (categoryId != null && !query.isBlank()) result = products.findByCategory_IdAndNameContainingIgnoreCase(categoryId, query, pageable);
        else if (categoryId != null) result = products.findByCategory_Id(categoryId, pageable);
        else if (!query.isBlank()) result = products.findByNameContainingIgnoreCase(query, pageable);
        else result = products.findAll(pageable);
        return new ProductPage(result.getContent().stream().map(this::view).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public List<ProductView> home(Long categoryId) {
        List<Product> result = categoryId == null
                ? products.findAll(Sort.by(Sort.Direction.ASC, "price"))
                : products.findByCategory_Id(categoryId).stream()
                    .sorted((a, b) -> a.getPrice().compareTo(b.getPrice())).toList();
        return result.stream().map(this::view).toList();
    }

    @Transactional(readOnly = true)
    public ProductView get(long id) { return view(find(id)); }

    @Transactional
    public ProductView create(String name, String description, Double price, Integer stock, Long categoryId, String imageUrl) {
        Product product = new Product();
        apply(product, name, description, price, stock, categoryId, imageUrl);
        return view(products.save(product));
    }

    @Transactional
    public ProductView update(long id, String name, String description, Double price, Integer stock, Long categoryId, String imageUrl) {
        Product product = find(id);
        apply(product, name, description, price, stock, categoryId, imageUrl);
        return view(products.save(product));
    }

    @Transactional
    public boolean delete(long id) {
        products.delete(find(id));
        return true;
    }

    private void apply(Product product, String name, String description, Double price, Integer stock, Long categoryId, String imageUrl) {
        if (name == null || name.isBlank() || name.trim().length() > 160) throw new IllegalArgumentException("Tên sản phẩm bắt buộc, tối đa 160 ký tự.");
        if (price == null || !Double.isFinite(price) || price <= 0) throw new IllegalArgumentException("Giá phải lớn hơn 0.");
        if (stock == null || stock < 0) throw new IllegalArgumentException("Tồn kho không được âm.");
        if (description != null && description.length() > 1000) throw new IllegalArgumentException("Mô tả tối đa 1000 ký tự.");
        Category category = categories.findById(categoryId == null ? -1 : categoryId)
                .orElseThrow(() -> new EntityNotFoundException("Vui lòng chọn danh mục hợp lệ."));
        product.setName(name.trim());
        product.setDescription(description == null ? "" : description.trim());
        product.setPrice(BigDecimal.valueOf(price));
        product.setStock(stock);
        product.setCategory(category);
        product.setImageUrl(imageUrl == null || imageUrl.isBlank() ? "/images/no-image.svg" : imageUrl.trim());
    }

    private Product find(long id) {
        return products.findById(id).orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sản phẩm #" + id));
    }

    private ProductView view(Product product) {
        return new ProductView(product.getId(), product.getName(), product.getDescription(), product.getPrice().doubleValue(),
                product.getStock(), product.getCategory().getId(), product.getCategory().getName(),
                product.getImageUrl() == null ? "/images/no-image.svg" : product.getImageUrl(), product.getCreatedAt().toString());
    }
}
