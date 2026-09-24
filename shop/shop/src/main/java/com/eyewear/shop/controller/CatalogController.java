package com.eyewear.shop.controller;

import com.eyewear.shop.dto.CatalogDTO.*;
import com.eyewear.shop.entity.ProductImage;
import com.eyewear.shop.entity.ProductVariant;
import com.eyewear.shop.service.CatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CatalogController {
    private final CatalogService catalogService;

    // ----- API ẢNH SẢN PHẨM -----
    @GetMapping("/products/{id}/images")
    public ResponseEntity<List<ProductImage>> getImages(@PathVariable Long id) {
        return ResponseEntity.ok(catalogService.getImages(id));
    }

    @PostMapping("/products/{id}/images")
    public ResponseEntity<ProductImage> uploadImage(@PathVariable Long id, @RequestBody ImageRequest req) {
        // Trong đồ án, bạn nhận URL ảnh (như chuỗi text) thay vì upload file Multipart cho đơn giản
        return ResponseEntity.ok(catalogService.addImage(id, req));
    }

    @DeleteMapping("/products/{productId}/images/{imageId}")
    public ResponseEntity<String> deleteImage(@PathVariable Long productId, @PathVariable Long imageId) {
        catalogService.deleteImage(imageId);
        return ResponseEntity.ok("Xóa ảnh thành công!");
    }

    @PatchMapping("/products/{productId}/images/{imageId}/main")
    public ResponseEntity<String> setMainImage(@PathVariable Long productId, @PathVariable Long imageId) {
        catalogService.setMainImage(productId, imageId);
        return ResponseEntity.ok("Đã đặt làm ảnh đại diện!");
    }

    // ----- API BIẾN THỂ (MÀU/SIZE) -----
    @GetMapping("/products/{id}/variants")
    public ResponseEntity<List<ProductVariant>> getVariants(@PathVariable Long id) {
        return ResponseEntity.ok(catalogService.getVariants(id));
    }

    @PostMapping("/admin/products/{id}/variants")
    public ResponseEntity<ProductVariant> addVariant(@PathVariable Long id, @RequestBody VariantRequest req) {
        return ResponseEntity.ok(catalogService.addVariant(id, req));
    }

    @PutMapping("/admin/variants/{id}")
    public ResponseEntity<ProductVariant> updateVariant(@PathVariable Long id, @RequestBody VariantRequest req) {
        return ResponseEntity.ok(catalogService.updateVariant(id, req));
    }

    @DeleteMapping("/admin/variants/{id}")
    public ResponseEntity<String> deleteVariant(@PathVariable Long id) {
        catalogService.deleteVariant(id);
        return ResponseEntity.ok("Xóa biến thể thành công!");
    }
}