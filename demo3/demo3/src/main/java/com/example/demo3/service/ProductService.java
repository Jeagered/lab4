package com.example.demo3.service;
import com.example.demo3.model.Product;
import com.example.demo3.model.Category;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;
import java.nio.file.*;
import java.io.IOException;
@Service
public class ProductService {

    List<Product> listProduct = new ArrayList<>();

    // initialize with some sample products
    public ProductService() {
        // using hardcoded categories for demonstration
        Category phone = new Category(1, "Điện thoại");
        Category laptop = new Category(2, "Laptop");
        Category none = new Category(3, "None");

        add(new Product(0, "iPhone 13", null, 20000000, phone));
       
    }

    public List<Product> getAll() {
        return listProduct;
    }

    public Product get(int id) {
        return listProduct.stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public void add(Product newProduct) {
        int maxId = listProduct.stream()
                .mapToInt(Product::getId)
                .max()
                .orElse(0);

        newProduct.setId(maxId + 1);
        listProduct.add(newProduct);
    }
    public void delete(int id) {
        Product find = get(id);
        if (find != null) {
            listProduct.remove(find);
        }
    }
    public void update(Product editProduct) {
        Product find = get(editProduct.getId());

        if (find != null) {
            find.setName(editProduct.getName());
            find.setPrice(editProduct.getPrice());
            find.setCategory(editProduct.getCategory());

            // Nếu có ảnh mới thì update
            if (editProduct.getImage() != null) {
                find.setImage(editProduct.getImage());
            }
        }
    }

    public void updateImage(Product newProduct, MultipartFile imageProduct) {
        String contentType = imageProduct.getContentType();
        if (contentType == null) {
            throw new IllegalArgumentException("Tệp tải lên không phải là hình ảnh!");
        }

        if (!imageProduct.isEmpty()) {
            try {
                Path dirImages = Paths.get("static/images");
                if (!Files.exists(dirImages)) {
                    Files.createDirectories(dirImages);
                }

                String newFileName = UUID.randomUUID() + "-" +
                        imageProduct.getOriginalFilename();

                Path pathFileUpload = dirImages.resolve(newFileName);

                Files.copy(imageProduct.getInputStream(),
                        pathFileUpload,
                        StandardCopyOption.REPLACE_EXISTING);

                newProduct.setImage(newFileName);

            } catch (IOException e) {
                e.printStackTrace(); // Handle the exception appropriately
            }
        }
    }
}