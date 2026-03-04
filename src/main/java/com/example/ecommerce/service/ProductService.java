package com.example.ecommerce.service;

import com.example.ecommerce.dto.CategoryDTO;
import com.example.ecommerce.dto.ProductRequestDTO;
import com.example.ecommerce.dto.ProductResponseDTO;
import com.example.ecommerce.entity.Category;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.repository.CategoryRepository;
import com.example.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
import com.example.ecommerce.dto.ProductFavoriteStatDTO; // Thêm import

import org.springframework.data.domain.PageRequest; // ✅ Thêm import
import com.example.ecommerce.repository.OrderDetailRepository; // ✅ Thêm import
import com.example.ecommerce.repository.OrderDetailRepository; // ✅ Thêm import



@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final OrderDetailRepository orderDetailRepository; // ✅ Thêm dependency

    private final FileStorageService fileStorageService;

    @Transactional(readOnly = true)
    public Page<ProductResponseDTO> getAllProducts(String keyword, Long categoryId, String sortBy, Pageable pageable) {

        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt"); // Mặc định
        if (sortBy != null) {
            switch (sortBy) {
                case "price-asc":
                    sort = Sort.by(Sort.Direction.ASC, "price");
                    break;
                case "price-desc":
                    sort = Sort.by(Sort.Direction.DESC, "price");
                    break;
            }
        }

        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);

        Page<Product> productPage = productRepository.searchAndFilterProducts(keyword, categoryId, sortedPageable);

        return productPage.map(this::convertToResponseDTO);
    }

    @Transactional(readOnly = true)
    public ProductResponseDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với id: " + id));
        return convertToResponseDTO(product);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponseDTO> getProductsByCategory(Long categoryId, Pageable pageable) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Không tìm thấy danh mục với id: " + categoryId);
        }
        Page<Product> productPage = productRepository.findByCategoryId(categoryId, pageable);
        List<ProductResponseDTO> dtos = productPage.getContent().stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
        return new PageImpl<>(dtos, pageable, productPage.getTotalElements());
    }

    @Transactional
    public ProductResponseDTO createProduct(ProductRequestDTO requestDTO) {
        Category category = categoryRepository.findById(requestDTO.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục với id: " + requestDTO.getCategoryId()));

        String imageUrl = fileStorageService.storeBase64Image(requestDTO.getImageData());

        Product product = new Product();
        mapRequestToEntity(requestDTO, product, category);
        product.setImageUrl(imageUrl);

        Product savedProduct = productRepository.save(product);
        return convertToResponseDTO(savedProduct);
    }

    @Transactional
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO requestDTO) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với id: " + id));

        Category category = categoryRepository.findById(requestDTO.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục với id: " + requestDTO.getCategoryId()));

        if (requestDTO.getImageData() != null && !requestDTO.getImageData().isEmpty()) {
            String imageUrl = fileStorageService.storeBase64Image(requestDTO.getImageData());
            product.setImageUrl(imageUrl);
        }

        mapRequestToEntity(requestDTO, product, category);

        Product updatedProduct = productRepository.save(product);
        return convertToResponseDTO(updatedProduct);
    }

    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy sản phẩm với id: " + id);
        }
        productRepository.deleteById(id);
    }

    // --- Private Helper Methods ---

    public ProductResponseDTO convertToResponseDTO(Product product) {
        ProductResponseDTO dto = new ProductResponseDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setStockQuantity(product.getStockQuantity());
        dto.setBrand(product.getBrand());
        dto.setPowerBtu(product.getPowerBtu());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());
        dto.setImageUrl(product.getImageUrl());

        if (product.getCategory() != null) {
            CategoryDTO categoryDTO = new CategoryDTO();
            categoryDTO.setId(product.getCategory().getId());
            categoryDTO.setName(product.getCategory().getName());
            categoryDTO.setDescription(product.getCategory().getDescription());
            dto.setCategory(categoryDTO);
        }

        // ✅ THÊM 2 DÒNG NÀY VÀO
        dto.setAverageRating(product.getAverageRating());
        dto.setReviewCount(product.getReviewCount());
        return dto;
    }

    private void mapRequestToEntity(ProductRequestDTO dto, Product product, Category category) {
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStockQuantity(dto.getStockQuantity());
        product.setBrand(dto.getBrand());
        product.setPowerBtu(dto.getPowerBtu());
        product.setCategory(category);
    }

    // Lấy tất cả sản phẩm (dành cho trang admin quản lý review)
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getAllProductsForReview() {
        // Lấy tất cả sản phẩm, có thể thêm điều kiện chỉ lấy sp có review > 0 nếu muốn
        return productRepository.findAll(Sort.by(Sort.Direction.DESC, "reviewCount"))
                .stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    // ✅ THÊM PHƯƠNG THỨC NÀY VÀO
    @Transactional(readOnly = true)
    public List<ProductFavoriteStatDTO> getProductFavoriteStats() {
        return productRepository.findProductFavoriteStats();
    }

    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getFeaturedProducts(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<Product> products = orderDetailRepository.findBestSellingProducts(pageable);
        return products.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }
}