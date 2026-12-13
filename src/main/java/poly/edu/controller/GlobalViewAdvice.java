package poly.edu.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import poly.edu.entity.Category;
import poly.edu.repository.CategoryRepository;
import poly.edu.service.CartService;

import java.util.List;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalViewAdvice {

    private final CartService cartService;
    private final CategoryRepository categoryRepository;

    @ModelAttribute("cartCount")
    public int cartCount(HttpSession session) {
        return cartService.getTotalQuantity(session);
    }

    @ModelAttribute("categories")
    public List<Category> categories() {
        return categoryRepository.findAll();
    }
}