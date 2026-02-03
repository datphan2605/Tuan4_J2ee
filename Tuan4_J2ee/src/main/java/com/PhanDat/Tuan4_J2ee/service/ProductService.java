package com.PhanDat.Tuan4_J2ee.service;

import com.PhanDat.Tuan4_J2ee.model.Product;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@Service
public class ProductService {
    private final List<Product> listProduct = new ArrayList<>();

    public List<Product> getAll() { return listProduct; }

    public void add(Product newProduct) {
        int maxId = listProduct.stream().mapToInt(Product::getId).max().orElse(0);
        newProduct.setId(maxId + 1);
        listProduct.add(newProduct);
    }

    public void updateImage(Product product, MultipartFile imageProduct) {
        if (!imageProduct.isEmpty()) {
            try {
                Path dirImages = Paths.get("src/main/resources/static/images");
                if (!Files.exists(dirImages)) Files.createDirectories(dirImages);

                String newFileName = UUID.randomUUID() + "_" + imageProduct.getOriginalFilename();
                Path pathFileUpload = dirImages.resolve(newFileName);
                Files.copy(imageProduct.getInputStream(), pathFileUpload, StandardCopyOption.REPLACE_EXISTING);
                product.setImage(newFileName);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    // 1. Tìm sản phẩm theo ID (Dùng cho chức năng Sửa)
    public Product get(int id) {
        return listProduct.stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);
    }

    // 2. Chức năng lưu sản phẩm sau khi sửa
    public void edit(Product editProduct) {
        Product find = get(editProduct.getId());
        if (find != null) {
            find.setName(editProduct.getName());
            find.setPrice(editProduct.getPrice());
            find.setCategory(editProduct.getCategory());

            // Chỉ thay đổi ảnh nếu người dùng có upload ảnh mới
            if (editProduct.getImage() != null && !editProduct.getImage().isEmpty()) {
                find.setImage(editProduct.getImage());
            }
        }
    }

    // 3. Chức năng xóa sản phẩm
    public void delete(int id) {
        listProduct.removeIf(p -> p.getId() == id);
    }
}