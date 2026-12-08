package vn.edu.hcmute.day8graphql.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hcmute.day8graphql.domain.Category;
import vn.edu.hcmute.day8graphql.domain.Product;
import vn.edu.hcmute.day8graphql.repository.CategoryRepository;
import vn.edu.hcmute.day8graphql.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataSeeder {
    @Bean
    ApplicationRunner seedShop(CategoryRepository categories, ProductRepository products) {
        return args -> seed(categories, products);
    }

    @Transactional
    void seed(CategoryRepository categories, ProductRepository products) {
        if (categories.count() > 0 || products.count() > 0) return;

        Category food = category("Thức ăn & dinh dưỡng", "Thức ăn hằng ngày và dinh dưỡng cho thú cưng.", "🥣");
        Category toys = category("Đồ chơi", "Đồ chơi vận động và giải trí an toàn.", "🧸");
        Category care = category("Chăm sóc & vệ sinh", "Sản phẩm vệ sinh, chăm sóc lông và sức khỏe.", "🫧");
        Category accessories = category("Phụ kiện", "Vòng cổ, dây dắt, ổ nằm và vật dụng cần thiết.", "🐾");
        categories.saveAll(List.of(food, toys, care, accessories));

        products.saveAll(List.of(
                product("Pate gà cho mèo 85g", "Pate mềm, bổ sung độ ẩm cho mèo trưởng thành.", "28000", 35, food),
                product("Bóng cao su gặm cho chó", "Bóng bền, phù hợp cho giờ chơi mỗi ngày.", "45000", 18, toys),
                product("Cát vệ sinh đậu nành 2.5kg", "Cát vón nhanh, hỗ trợ khử mùi khay vệ sinh.", "89000", 24, care),
                product("Vòng cổ phản quang size M", "Vòng cổ điều chỉnh được, có dải phản quang.", "99000", 12, accessories),
                product("Hạt dinh dưỡng cho chó 1kg", "Khẩu phần cân bằng cho chó trưởng thành.", "125000", 16, food),
                product("Cần câu lông vũ cho mèo", "Đồ chơi tương tác giúp mèo vận động.", "55000", 21, toys),
                product("Lược chải lông 2 mặt", "Lược gỡ rối và loại bỏ lông rụng nhẹ nhàng.", "119000", 9, care),
                product("Đệm nằm thú cưng size S", "Đệm êm, vỏ có thể tháo để vệ sinh.", "189000", 7, accessories)
        ));
    }

    private Category category(String name, String description, String icon) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        category.setIcon(icon);
        return category;
    }

    private Product product(String name, String description, String price, int stock, Category category) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setStock(stock);
        product.setCategory(category);
        product.setImageUrl("/images/no-image.svg");
        return product;
    }
}
