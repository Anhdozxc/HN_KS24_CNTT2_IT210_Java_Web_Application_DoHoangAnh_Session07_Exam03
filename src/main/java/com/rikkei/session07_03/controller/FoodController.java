package com.rikkei.session07_03.controller;

import com.rikkei.session07_03.model.Food;
import com.rikkei.session07_03.service.FoodStore;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Controller
public class FoodController {

    private static final String UPLOAD_DIR = "C:/RikkeiFood_Temp/";
    private static final List<String> CATEGORIES = List.of("Khai vị", "Món chính", "Đồ uống", "Tráng miệng");

    private final FoodStore foodStore;

    public FoodController(FoodStore foodStore) {
        this.foodStore = foodStore;
    }

    @GetMapping({"/", "/foods/new"})
    public String showForm(Model model) {
        model.addAttribute("food", new Food());
        model.addAttribute("categories", CATEGORIES);
        model.addAttribute("foods", foodStore.getFoods());
        return "food-form";
    }

    @PostMapping("/foods")
    public String addFood(
            @ModelAttribute("food") Food food,
            @RequestParam("image") MultipartFile file,
            Model model
    ) {
        String imageError = validateImage(file);
        if (imageError != null) {
            return buildErrorResponse(model, food, imageError);
        }

        if (food.getPrice() == null || food.getPrice() < 0) {
            return buildErrorResponse(model, food, "Giá tiền phải lớn hơn hoặc bằng 0.");
        }

        try {
            File uploadDirectory = new File(UPLOAD_DIR);
            if (!uploadDirectory.exists()) {
                uploadDirectory.mkdirs();
            }

            String extension = getExtension(file.getOriginalFilename());
            String savedFileName = UUID.randomUUID() + "." + extension;
            File destination = new File(uploadDirectory, savedFileName);
            file.transferTo(destination);

            food.setImagePath(destination.getAbsolutePath());
            foodStore.addFood(food);

            System.out.println("Mon vua them: " + food);
            System.out.println("Tong so mon: " + foodStore.size());

            model.addAttribute("successMessage", "Thêm món ăn thành công.");
            model.addAttribute("food", new Food());
            model.addAttribute("categories", CATEGORIES);
            model.addAttribute("foods", foodStore.getFoods());
            return "food-form";
        } catch (IOException e) {
            return buildErrorResponse(model, food, "Không thể lưu file ảnh. Vui lòng thử lại.");
        }
    }

    private String validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return "Bạn phải chọn ảnh món ăn.";
        }

        String originalFileName = file.getOriginalFilename();
        if (!StringUtils.hasText(originalFileName)) {
            return "Tên file ảnh không hợp lệ.";
        }

        String extension = getExtension(originalFileName);
        if (!List.of("jpg", "jpeg", "png").contains(extension.toLowerCase())) {
            return "Chỉ chấp nhận file .jpg, .jpeg, .png.";
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return "File tải lên phải là định dạng ảnh (image/*).";
        }

        return null;
    }

    private String buildErrorResponse(Model model, Food food, String errorMessage) {
        model.addAttribute("imageError", errorMessage);
        model.addAttribute("food", food);
        model.addAttribute("categories", CATEGORIES);
        model.addAttribute("foods", foodStore.getFoods());
        return "food-form";
    }

    private String getExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot == -1 || lastDot == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(lastDot + 1);
    }
}

