package poly.edu.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import poly.edu.dto.ContactFormDto;
import poly.edu.dto.PreorderFormDto;
import poly.edu.entity.Account;
import poly.edu.entity.Invoice;
import poly.edu.entity.Product;
import poly.edu.interceptor.AuthInterceptor;
import poly.edu.repository.InvoiceRepository;
import poly.edu.repository.ProductRepository;
import poly.edu.service.StoreContentService;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class PageExtraController {

    private final StoreContentService contentService;
    private final InvoiceRepository invoiceRepository;
    private final ProductRepository productRepository;

    /* ==================== 1. TIN TỨC HOT & BÀI VIẾT ==================== */
    @GetMapping("/news")
    public String newsList(@RequestParam(name = "category", required = false) String category, Model model) {
        model.addAttribute("articles", contentService.getArticles(category));
        model.addAttribute("selectedCategory", category != null ? category : "Tất cả");
        model.addAttribute("viewName", "home/news");
        return "layout/main";
    }

    @GetMapping("/news/article")
    public String newsArticle(@RequestParam(name = "id", required = false) String id, Model model) {
        model.addAttribute("article", contentService.getArticleById(id));
        model.addAttribute("moreArticles", contentService.getArticles("Tất cả"));
        model.addAttribute("viewName", "home/article");
        return "layout/main";
    }

    /* ==================== 2. PRE-ORDER RESERVATION ==================== */
    @GetMapping("/preorder")
    public String preorderForm(@RequestParam(name = "product", required = false) String product,
                               HttpSession session, Model model) {
        PreorderFormDto form = new PreorderFormDto();
        form.setProductTitle(product != null && !product.isBlank()
                ? product
                : "MGEX 1/100 Strike Freedom & Combo Decal Nước");
        Account user = (Account) session.getAttribute(AuthInterceptor.AUTH_SESSION_KEY);
        if (user != null) {
            form.setFullName(user.getFullname());
            form.setPhone(user.getPhone());
            form.setEmail(user.getEmail());
        }
        model.addAttribute("preorderForm", form);
        model.addAttribute("viewName", "home/preorder");
        return "layout/main";
    }

    @PostMapping("/preorder")
    public String submitPreorder(@Valid @ModelAttribute("preorderForm") PreorderFormDto form,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("viewName", "home/preorder");
            return "layout/main";
        }
        contentService.savePreorder(form);
        ra.addFlashAttribute("successMsg",
                "Đã ghi nhận đặt trước \"" + form.getProductTitle() + "\" (SL: " + form.getQuantity() + "). Nhân viên sẽ liên hệ qua SĐT " + form.getPhone() + "!");
        return "redirect:/preorder";
    }

    /* ==================== 3. LIÊN HỆ (CONTACT PAGE) ==================== */
    @GetMapping("/contact")
    public String contactForm(HttpSession session, Model model) {
        ContactFormDto form = new ContactFormDto();
        Account user = (Account) session.getAttribute(AuthInterceptor.AUTH_SESSION_KEY);
        if (user != null) {
            form.setFullName(user.getFullname());
            form.setPhone(user.getPhone());
            form.setEmail(user.getEmail());
        }
        model.addAttribute("contactForm", form);
        model.addAttribute("viewName", "home/contact");
        return "layout/main";
    }

    @PostMapping("/contact")
    public String submitContact(@Valid @ModelAttribute("contactForm") ContactFormDto form,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("viewName", "home/contact");
            return "layout/main";
        }
        contentService.saveContact(form);
        ra.addFlashAttribute("successMsg",
                "Đã gửi tin nhắn liên hệ thành công! DEVHOBBY sẽ phản hồi qua Zalo/Email " + form.getEmail() + ".");
        return "redirect:/contact";
    }

    /* ==================== 4. BÀN LÀM VIỆC STAFF (/staff/**) ==================== */
    @GetMapping("/staff/orders")
    public String staffOrders(@RequestParam(name = "status", required = false) String status, Model model) {
        List<Invoice> list = (status != null && !status.isBlank())
                ? invoiceRepository.findByStatusOrderByInvoiceDateDesc(status.trim().toUpperCase())
                : invoiceRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        model.addAttribute("invoices", list);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("viewName", "staff/orders");
        return "layout/main";
    }

    @PostMapping("/staff/orders/{id}/status")
    public String staffUpdateOrderStatus(@PathVariable("id") Long id,
                                         @RequestParam("status") String status,
                                         RedirectAttributes ra) {
        Invoice inv = invoiceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hóa đơn #" + id));
        inv.setStatus(status.trim().toUpperCase());
        invoiceRepository.save(inv);
        ra.addFlashAttribute("successMsg", "Đã cập nhật trạng thái đơn #" + id + " -> " + inv.getStatus());
        return "redirect:/staff/orders";
    }

    @GetMapping("/staff/inventory")
    public String staffInventory(Model model) {
        model.addAttribute("products", productRepository.findAll(Sort.by(Sort.Direction.ASC, "id")));
        model.addAttribute("viewName", "staff/inventory");
        return "layout/main";
    }

    @PostMapping("/staff/inventory/adjust")
    public String staffAdjustInventory(@RequestParam("productId") Integer productId,
                                       @RequestParam("delta") int delta,
                                       RedirectAttributes ra) {
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm #" + productId));
        int next = Math.max(0, (p.getStockQuantity() != null ? p.getStockQuantity() : 0) + delta);
        p.setStockQuantity(next);
        productRepository.save(p);
        ra.addFlashAttribute("successMsg", "Đã cập nhật tồn kho \"" + p.getName() + "\" -> " + next);
        return "redirect:/staff/inventory";
    }
}