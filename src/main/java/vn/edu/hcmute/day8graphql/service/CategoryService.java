package vn.edu.hcmute.day8graphql.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hcmute.day8graphql.domain.Category;
import vn.edu.hcmute.day8graphql.dto.CategoryPage;
import vn.edu.hcmute.day8graphql.dto.CategoryView;
import vn.edu.hcmute.day8graphql.repository.CategoryRepository;
import vn.edu.hcmute.day8graphql.repository.ProductRepository;

@Service
public class CategoryService {
    private final CategoryRepository categories;
    private final ProductRepository products;

    public CategoryService(CategoryRepository categories, ProductRepository products) {
        this.categories = categories;
        this.products = products;
    }

    @Transactional(readOnly = true)
    public CategoryPage list(String keyword, Integer page, Integer size) {
        int currentPage = page == null ? 0 : page;
        int pageSize = size == null ? 10 : size;
        if (currentPage < 0 || pageSize < 1 || pageSize > 50) throw new IllegalArgumentException("Tham số phân trang không hợp lệ.");
        PageRequest pageable = PageRequest.of(currentPage, pageSize, Sort.by("name").ascending());
        Page<Category> result = keyword == null || keyword.isBlank()
                ? categories.findAll(pageable) : categories.findByNameContainingIgnoreCase(keyword.trim(), pageable);
        return new CategoryPage(result.getContent().stream().map(this::view).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public java.util.List<CategoryView> all() {
        return categories.findAll(Sort.by("name").ascending()).stream().map(this::view).toList();
    }

    @Transactional(readOnly = true)
    public CategoryView get(long id) { return view(find(id)); }

    @Transactional
    public CategoryView create(String name, String description, String icon) {
        String cleanName = cleanName(name);
        if (categories.existsByNameIgnoreCase(cleanName)) throw new IllegalArgumentException("Tên danh mục đã tồn tại.");
        Category category = new Category();
        category.setName(cleanName);
        category.setDescription(cleanDescription(description));
        category.setIcon(cleanIcon(icon));
        return view(categories.save(category));
    }

    @Transactional
    public CategoryView update(long id, String name, String description, String icon) {
        Category category = find(id);
        String cleanName = cleanName(name);
        if (categories.existsByNameIgnoreCaseAndIdNot(cleanName, id)) throw new IllegalArgumentException("Tên danh mục đã tồn tại.");
        category.setName(cleanName);
        category.setDescription(cleanDescription(description));
        category.setIcon(cleanIcon(icon));
        return view(categories.save(category));
    }

    @Transactional
    public boolean delete(long id) {
        Category category = find(id);
        if (products.existsByCategory_Id(id)) throw new IllegalArgumentException("Chuyển hoặc xóa sản phẩm trước khi xóa danh mục.");
        categories.delete(category);
        return true;
    }

    private Category find(long id) {
        return categories.findById(id).orElseThrow(() -> new EntityNotFoundException("Không tìm thấy danh mục #" + id));
    }

    private CategoryView view(Category category) {
        return new CategoryView(category.getId(), category.getName(), category.getDescription(),
                cleanIcon(category.getIcon()), products.countByCategory_Id(category.getId()));
    }

    private String cleanName(String name) {
        if (name == null || name.isBlank() || name.trim().length() > 100) throw new IllegalArgumentException("Tên danh mục bắt buộc, tối đa 100 ký tự.");
        return name.trim();
    }

    private String cleanDescription(String value) {
        if (value != null && value.length() > 500) throw new IllegalArgumentException("Mô tả danh mục tối đa 500 ký tự.");
        return value == null ? "" : value.trim();
    }

    private String cleanIcon(String value) { return value == null || value.isBlank() ? "🐾" : value.trim(); }
}
