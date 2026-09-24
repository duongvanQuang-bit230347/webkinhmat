package com.eyewear.shop.controller;

import com.eyewear.shop.dto.ProductDTO;
import com.eyewear.shop.entity.Category;
import com.eyewear.shop.entity.Product;
import com.eyewear.shop.repository.CategoryRepository;
import com.eyewear.shop.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductRepository productRepo;
    private final CategoryRepository categoryRepo;

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productRepo.findAll());
    }

    // ĐÂY LÀ HÀM CÒN THIẾU ĐỂ TRANG CHI TIẾT HIỂN THỊ ĐƯỢC GIÁ VÀ TÊN KÍNH
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return productRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {
        return ResponseEntity.ok(productRepo.filterProducts(keyword, categoryId, minPrice, maxPrice));
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody ProductDTO dto) {
        Category category = null;
        if (dto.getCategoryId() != null) {
            category = categoryRepo.findById(dto.getCategoryId()).orElse(null);
        }

        Product p = Product.builder()
                .name(dto.getName())
                .productCode(dto.getProductCode())
                .price(dto.getPrice())
                .frameMaterial(dto.getFrameMaterial())
                .color(dto.getColor())
                .targetGender(dto.getTargetGender())
                .stockQuantity(dto.getStockQuantity())
                .imageUrl(dto.getImageUrl())
                .category(category)
                .build();
        return ResponseEntity.ok(productRepo.save(p));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long id) {
        productRepo.deleteById(id);
        return ResponseEntity.ok("Xóa sản phẩm thành công!");
    }
}