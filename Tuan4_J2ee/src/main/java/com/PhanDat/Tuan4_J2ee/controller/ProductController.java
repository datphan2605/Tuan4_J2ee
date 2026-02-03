package com.PhanDat.Tuan4_J2ee.controller;

import com.PhanDat.Tuan4_J2ee.model.Product;
import com.PhanDat.Tuan4_J2ee.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/products")
public class ProductController {
    @Autowired
    private ProductService productService;
    // Tạm thời khởi tạo nhanh CategoryService nếu bạn chưa có
    private final String[] categories = {"Điện thoại", "Laptop"};

    @GetMapping("")
    public String index(Model model) {
        model.addAttribute("listproduct", productService.getAll());
        return "product/products";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categories);
        return "product/create";
    }

    @PostMapping("/create")
    public String save(@Valid @ModelAttribute("product") Product product,
                       BindingResult result,
                       @RequestParam("imageProduct") MultipartFile imageProduct,
                       Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categories);
            return "product/create";
        }

        // --- THÊM ĐOẠN NÀY ĐỂ GÁN TÊN DANH MỤC ---
        if (product.getCategory() != null) {
            // Nếu ID = 1 thì set tên là Điện thoại, ngược lại là Laptop
            // (Làm tạm cách này vì bạn chưa có Database thật)
            String name = product.getCategory().getId() == 1 ? "Điện thoại" : "Laptop";
            product.getCategory().setName(name);
        }
        // ------------------------------------------

        productService.updateImage(product, imageProduct);
        productService.add(product);
        return "redirect:/products";
    }
    // 1. Hiển thị form sửa sản phẩm (GET)
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable("id") int id, Model model) {
        Product product = productService.get(id);
        if (product == null) {
            return "redirect:/products"; // Nếu không tìm thấy thì quay về danh sách
        }
        model.addAttribute("product", product);
        model.addAttribute("categories", categories);
        return "product/edit"; // Trả về file edit.html
    }

    // 2. Xử lý lưu dữ liệu sửa (POST)
    @PostMapping("/edit")
    public String edit(@Valid @ModelAttribute("product") Product editProduct,
                       BindingResult result,
                       @RequestParam("imageProduct") MultipartFile imageProduct,
                       Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categories);
            return "product/edit";
        }

        // --- BỔ SUNG ĐOẠN NÀY ĐỂ FIX LỖI MẤT TÊN DANH MỤC KHI EDIT ---
        if (editProduct.getCategory() != null) {
            String name = editProduct.getCategory().getId() == 1 ? "Điện thoại" : "Laptop";
            editProduct.getCategory().setName(name);
        }
        // -----------------------------------------------------------

        if (imageProduct != null && !imageProduct.isEmpty()) {
            productService.updateImage(editProduct, imageProduct);
        }

        productService.edit(editProduct);
        return "redirect:/products";
    }

    // 3. Xử lý xóa sản phẩm
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable("id") int id) {
        productService.delete(id);
        return "redirect:/products";
    }
}
