package com.eyewear.shop.service;

import com.eyewear.shop.dto.CatalogDTO.*;
import com.eyewear.shop.entity.Product;
import com.eyewear.shop.entity.ProductImage;
import com.eyewear.shop.entity.ProductVariant;
import com.eyewear.shop.repository.ProductImageRepository;
import com.eyewear.shop.repository.ProductRepository;
import com.eyewear.shop.repository.ProductVariantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CatalogService {
    private final ProductRepository productRepo;
    private final ProductImageRepository imageRepo;
    private final ProductVariantRepository variantRepo;

    // --- Xử lý ẢNH (Image) ---
    public List<ProductImage> getImages(Long productId) {
        return imageRepo.findByProductId(productId);
    }

    public ProductImage addImage(Long productId, ImageRequest req) {
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));

        if (req.getIsMain() != null && req.getIsMain()) {
            resetMainImages(productId); // Hủy ảnh chính cũ
        }

        ProductImage img = ProductImage.builder()
                .product(product)
                .imageUrl(req.getImageUrl())
                .isMain(req.getIsMain() != null ? req.getIsMain() : false)
                .build();
        return imageRepo.save(img);
    }

    public void deleteImage(Long imageId) {
        imageRepo.deleteById(imageId);
    }

    public void setMainImage(Long productId, Long imageId) {
        resetMainImages(productId);
        ProductImage img = imageRepo.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Ảnh không tồn tại"));
        img.setIsMain(true);
        imageRepo.save(img);
    }

    private void resetMainImages(Long productId) {
        List<ProductImage> images = imageRepo.findByProductId(productId);
        for (ProductImage img : images) {
            img.setIsMain(false);
            imageRepo.save(img);
        }
    }

    // --- Xử lý BIẾN THỂ (Variant) ---
    public List<ProductVariant> getVariants(Long productId) {
        return variantRepo.findByProductId(productId);
    }

    public ProductVariant addVariant(Long productId, VariantRequest req) {
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));

        ProductVariant variant = ProductVariant.builder()
                .product(product)
                .color(req.getColor())
                .size(req.getSize())
                .stockQuantity(req.getStockQuantity())
                .build();
        return variantRepo.save(variant);
    }

    public ProductVariant updateVariant(Long variantId, VariantRequest req) {
        ProductVariant variant = variantRepo.findById(variantId)
                .orElseThrow(() -> new RuntimeException("Biến thể không tồn tại"));
        if (req.getColor() != null) variant.setColor(req.getColor());
        if (req.getSize() != null) variant.setSize(req.getSize());
        if (req.getStockQuantity() != null) variant.setStockQuantity(req.getStockQuantity());
        return variantRepo.save(variant);
    }

    public void deleteVariant(Long variantId) {
        variantRepo.deleteById(variantId);
    }
}