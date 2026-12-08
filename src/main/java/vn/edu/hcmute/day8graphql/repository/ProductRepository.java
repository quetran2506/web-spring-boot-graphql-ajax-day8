package vn.edu.hcmute.day8graphql.repository;

import vn.edu.hcmute.day8graphql.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Page<Product> findByNameContainingIgnoreCase(String keyword, Pageable pageable);
    Page<Product> findByCategory_Id(Long categoryId, Pageable pageable);
    Page<Product> findByCategory_IdAndNameContainingIgnoreCase(Long categoryId, String keyword, Pageable pageable);
    List<Product> findByCategory_Id(Long categoryId);
    boolean existsByCategory_Id(Long categoryId);
    long countByCategory_Id(Long categoryId);
}
