package com.example.ecommerce_springboot.controller;

import com.example.ecommerce_springboot.model.Category;
import com.example.ecommerce_springboot.repository.CategoryRepository;
import com.example.ecommerce_springboot.repository.ProductRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/dashboard/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryController(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public String listCategories(Model model) {
        List<Category> categories = categoryRepository.findAllByOrderByIdDesc();
        model.addAttribute("categories", categories);
        return "dashboard/categories";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("category", new Category());
        model.addAttribute("isEdit", false);
        return "dashboard/category-form";
    }

    @PostMapping("/save")
    public String saveCategory(@ModelAttribute Category category, RedirectAttributes redirectAttributes) {
        categoryRepository.save(category);
        redirectAttributes.addFlashAttribute("success", "Category saved successfully!");
        return "redirect:/dashboard/categories";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Category category = categoryRepository.findById(id).orElse(null);
        if (category == null) {
            redirectAttributes.addFlashAttribute("error", "Category not found.");
            return "redirect:/dashboard/categories";
        }
        model.addAttribute("category", category);
        model.addAttribute("isEdit", true);
        return "dashboard/category-form";
    }

    @PostMapping("/update")
    public String updateCategory(@ModelAttribute Category category, RedirectAttributes redirectAttributes) {
        categoryRepository.save(category);
        redirectAttributes.addFlashAttribute("success", "Category updated successfully!");
        return "redirect:/dashboard/categories";
    }

    // Delete with product check and logs
    @PostMapping("/delete/{id}")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        System.out.println("Attempting to delete category id = " + id);

        if (!categoryRepository.existsById(id)) {
            redirectAttributes.addFlashAttribute("error", "Category not found.");
            System.out.println("Category not found with id = " + id);
            return "redirect:/dashboard/categories";
        }

        boolean hasProducts = productRepository.existsByCategoryId(id);
        System.out.println("Category has linked products? " + hasProducts);

        if (hasProducts) {
            redirectAttributes.addFlashAttribute("error", "Cannot delete category because it has linked products.");
            return "redirect:/dashboard/categories";
        }

        categoryRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Category deleted successfully!");
        System.out.println("Deleted category id = " + id);

        return "redirect:/dashboard/categories";
    }

    @GetMapping("/view/{id}")
    public String viewCategory(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Category category = categoryRepository.findById(id).orElse(null);
        if (category == null) {
            redirectAttributes.addFlashAttribute("error", "Category not found.");
            return "redirect:/dashboard/categories";
        }
        model.addAttribute("category", category);
        return "dashboard/category-view";
    }

    // JSON API endpoints omitted for brevity but can be added similarly
}
