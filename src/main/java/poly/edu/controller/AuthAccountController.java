package poly.edu.controller;
import java.util.List;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import poly.edu.dto.ChangePasswordDto;
import poly.edu.dto.LoginFormDto;
import poly.edu.dto.RegisterFormDto;
import poly.edu.entity.Account;
import poly.edu.entity.Invoice;
import poly.edu.entity.InvoiceDetail;
import poly.edu.repository.InvoiceDetailRepository;
import poly.edu.repository.InvoiceRepository;
import poly.edu.interceptor.AuthInterceptor;
import poly.edu.repository.AccountRepository;
import poly.edu.service.AuthService;

import java.security.SecureRandom;
import java.util.*;
import java.util.regex.Pattern;

@Controller
@RequiredArgsConstructor
public class AuthAccountController {

    private final AuthService authService;
    private final AccountRepository accountRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceDetailRepository invoiceDetailRepository;

    private static final Pattern VN_PHONE_PATTERN = Pattern.compile("^(0|\\+84)(3|5|7|8|9)[0-9]{8}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final SecureRandom RANDOM = new SecureRandom();

    @GetMapping("/auth/login")
    public String loginForm(Model model) {
        model.addAttribute("loginForm", new LoginFormDto());
        model.addAttribute("viewName", "auth/login");
        return "layout/main";
    }

    @PostMapping("/auth/login")
    public String doLogin(@Valid @ModelAttribute("loginForm") LoginFormDto form,
                          BindingResult bindingResult,
                          HttpSession session,
                          Model model,
                          RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("viewName", "auth/login");
            return "layout/main";
        }
        try {
            Account user = authService.login(form.getUsernameOrEmail(), form.getPassword());
            session.setAttribute(AuthInterceptor.AUTH_SESSION_KEY, user);
            String target = (String) session.getAttribute("REDIRECT_AFTER_LOGIN");
            session.removeAttribute("REDIRECT_AFTER_LOGIN");
            ra.addFlashAttribute("successMsg", "Xin chào " + user.getFullname() + " (" + user.getRole() + ")");
            if (target != null && !target.isBlank() && !target.startsWith("/auth")) {
                return "redirect:" + target;
            }
            if ("ADMIN".equalsIgnoreCase(user.getRole())) return "redirect:/admin/reports";
            if ("STAFF".equalsIgnoreCase(user.getRole())) return "redirect:/staff/orders";
            return "redirect:/";
        } catch (Exception e) {
            model.addAttribute("errorMsg", e.getMessage());
            model.addAttribute("viewName", "auth/login");
            return "layout/main";
        }
    }

    @GetMapping("/auth/register")
    public String registerForm(Model model) {
        model.addAttribute("registerForm", new RegisterFormDto());
        model.addAttribute("viewName", "auth/register");
        return "layout/main";
    }

    @PostMapping("/auth/register")
    public String doRegister(@Valid @ModelAttribute("registerForm") RegisterFormDto form,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("viewName", "auth/register");
            return "layout/main";
        }
        try {
            Account acc = new Account();
            acc.setUsername(form.getUsername().trim());
            acc.setPassword(form.getPassword());
            acc.setFullname(form.getFullname().trim());
            acc.setEmail(form.getEmail().trim());
            acc.setPhone(form.getPhone() != null ? form.getPhone().trim() : null);
            authService.registerCustomer(acc);
            ra.addFlashAttribute("successMsg", "Đăng ký thành công! Bạn có thể đăng nhập ngay.");
            return "redirect:/auth/login";
        } catch (Exception e) {
            model.addAttribute("errorMsg", e.getMessage());
            model.addAttribute("viewName", "auth/register");
            return "layout/main";
        }
    }

    @GetMapping("/auth/forgot-password")
    public String forgotPasswordPage(Model model) {
        model.addAttribute("viewName", "auth/forgot-password");
        return "layout/main";
    }

    @GetMapping("/auth/reset-password")
    public String resetPasswordPage(Model model) {
        model.addAttribute("viewName", "auth/forgot-password");
        return "layout/main";
    }

    @GetMapping("/auth/logout")
    public String logout(HttpSession session, RedirectAttributes ra) {
        session.removeAttribute(AuthInterceptor.AUTH_SESSION_KEY);
        ra.addFlashAttribute("successMsg", "Đã đăng xuất khỏi hệ thống.");
        return "redirect:/";
    }

    @GetMapping("/auth/access-denied")
    public String accessDenied(Model model) {
        model.addAttribute("viewName", "auth/access-denied");
        return "layout/main";
    }

    @GetMapping("/account/profile")
    public String profile(HttpSession session, Model model) {
        Account user = (Account) session.getAttribute(AuthInterceptor.AUTH_SESSION_KEY);
        Account fresh = accountRepository.findById(user.getId()).orElse(user);
        List<Invoice> myOrders = invoiceRepository.findByAccount_IdOrderByInvoiceDateDesc(fresh.getId());
        double totalSpent = 0.0;
        for (Invoice inv : myOrders) {
            if (!"CANCELLED".equalsIgnoreCase(inv.getStatus())) {
                for (InvoiceDetail d : invoiceDetailRepository.findByInvoice_Id(inv.getId())) {
                    totalSpent += (d.getPrice() != null ? d.getPrice() : 0.0) * (d.getQuantity() != null ? d.getQuantity() : 0);
                }
            }
        }
        model.addAttribute("account", fresh);
        model.addAttribute("orderCount", myOrders.size());
        model.addAttribute("totalSpent", totalSpent);
        model.addAttribute("recentOrders", myOrders.stream().limit(3).toList());
        model.addAttribute("viewName", "account/profile");
        return "layout/main";
    }

    @PostMapping("/account/profile")
    public String updateProfile(@RequestParam("fullname") String fullname,
                                @RequestParam("email") String email,
                                @RequestParam(name = "phone", required = false) String phone,
                                @RequestParam(name = "newPassword", required = false) String newPassword,
                                HttpSession session,
                                RedirectAttributes ra) {
        String cleanEmail = email != null ? email.trim() : "";
        String cleanPhone = phone != null ? phone.trim() : "";
        if (fullname == null || fullname.isBlank()) {
            ra.addFlashAttribute("errorMsg", "Họ và tên không được để trống.");
            return "redirect:/account/profile";
        }
        if (!EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            ra.addFlashAttribute("errorMsg", "Email không đúng định dạng (VD: name@gmail.com).");
            return "redirect:/account/profile";
        }
        if (!cleanPhone.isBlank() && !VN_PHONE_PATTERN.matcher(cleanPhone).matches()) {
            ra.addFlashAttribute("errorMsg", "Số điện thoại Việt Nam không hợp lệ (VD: 0912345678).");
            return "redirect:/account/profile";
        }

        Account sessionUser = (Account) session.getAttribute(AuthInterceptor.AUTH_SESSION_KEY);
        Account acc = accountRepository.findById(sessionUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));
        acc.setFullname(fullname.trim());
        acc.setEmail(cleanEmail);
        acc.setPhone(cleanPhone.isBlank() ? null : cleanPhone);
        if (newPassword != null && !newPassword.isBlank()) {
            if (newPassword.length() < 6) {
                ra.addFlashAttribute("errorMsg", "Mật khẩu mới phải từ 6 ký tự.");
                return "redirect:/account/profile";
            }
            acc.setPassword(newPassword);
        }
        Account saved = accountRepository.save(acc);
        session.setAttribute(AuthInterceptor.AUTH_SESSION_KEY, saved);
        ra.addFlashAttribute("successMsg", "Đã cập nhật thông tin tài khoản.");
        return "redirect:/account/profile";
    }

    @GetMapping("/account/change-password")
    public String changePasswordForm(Model model) {
        model.addAttribute("changePasswordForm", new ChangePasswordDto());
        model.addAttribute("viewName", "account/change-password");
        return "layout/main";
    }

    @PostMapping("/account/change-password")
    public String doChangePassword(@Valid @ModelAttribute("changePasswordForm") ChangePasswordDto form,
                                   BindingResult bindingResult,
                                   HttpSession session,
                                   Model model,
                                   RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("viewName", "account/change-password");
            return "layout/main";
        }
        Account sessionUser = (Account) session.getAttribute(AuthInterceptor.AUTH_SESSION_KEY);
        Account acc = accountRepository.findById(sessionUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));

        if (!acc.getPassword().equals(form.getCurrentPassword())) {
            model.addAttribute("errorMsg", "Mật khẩu hiện tại không chính xác.");
            model.addAttribute("viewName", "account/change-password");
            return "layout/main";
        }
        if (!form.getNewPassword().equals(form.getConfirmPassword())) {
            model.addAttribute("errorMsg", "Xác nhận mật khẩu mới không khớp.");
            model.addAttribute("viewName", "account/change-password");
            return "layout/main";
        }
        acc.setPassword(form.getNewPassword());
        Account saved = accountRepository.save(acc);
        session.setAttribute(AuthInterceptor.AUTH_SESSION_KEY, saved);
        ra.addFlashAttribute("successMsg", "Đã đổi mật khẩu tài khoản thành công!");
        return "redirect:/account/change-password";
    }

    /* ==================== FORGOT PASSWORD OTP (DB-BACKED JSON API) ==================== */
    @PostMapping("/api/auth/send-otp")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> sendOtp(@RequestBody Map<String, String> body, HttpSession session) {
        String username = body.getOrDefault("username", "").trim();
        String contact = body.getOrDefault("contact", "").trim();

        if (username.isBlank() || contact.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("ok", false, "message", "Vui lòng nhập tên đăng nhập và Email hoặc SĐT."));
        }
        if (!EMAIL_PATTERN.matcher(contact).matches() && !VN_PHONE_PATTERN.matcher(contact).matches()) {
            return ResponseEntity.badRequest().body(Map.of("ok", false, "message", "Số điện thoại hoặc Email không đúng định dạng."));
        }

        Optional<Account> opt = accountRepository.findByUsername(username);
        if (opt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("ok", false, "message", "Không tìm thấy tài khoản @" + username + " trong hệ thống."));
        }
        Account acc = opt.get();
        boolean matchEmail = acc.getEmail() != null && acc.getEmail().equalsIgnoreCase(contact);
        boolean matchPhone = acc.getPhone() != null && acc.getPhone().equalsIgnoreCase(contact);
        if (!matchEmail && !matchPhone) {
            return ResponseEntity.badRequest().body(Map.of("ok", false, "message", "Email hoặc SĐT không khớp với dữ liệu tài khoản @" + username + "."));
        }

        String otp = String.format("%06d", RANDOM.nextInt(1_000_000));
        session.setAttribute("OTP_CODE", otp);
        session.setAttribute("OTP_USERNAME", acc.getUsername());
        session.setAttribute("OTP_EXPIRES_AT", System.currentTimeMillis() + 5 * 60_000L);

        String masked = contact.contains("@")
                ? contact.substring(0, Math.min(2, contact.indexOf('@'))) + "***" + contact.substring(contact.indexOf('@'))
                : contact.substring(0, Math.min(3, contact.length())) + "****" + contact.substring(Math.max(0, contact.length() - 3));

        return ResponseEntity.ok(Map.of(
                "ok", true,
                "maskedTarget", masked,
                "otpPreview", otp,
                "message", "Đã gửi mã OTP 6 số tới " + masked
        ));
    }

    @PostMapping("/api/auth/reset-password")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> resetPassword(@RequestBody Map<String, String> body, HttpSession session) {
        String otp = body.getOrDefault("otp", "").trim();
        String newPassword = body.getOrDefault("newPassword", "");

        String sessionOtp = (String) session.getAttribute("OTP_CODE");
        String sessionUser = (String) session.getAttribute("OTP_USERNAME");
        Long expiresAt = (Long) session.getAttribute("OTP_EXPIRES_AT");

        if (sessionOtp == null || sessionUser == null || expiresAt == null || System.currentTimeMillis() > expiresAt) {
            return ResponseEntity.badRequest().body(Map.of("ok", false, "message", "Mã OTP đã hết hạn hoặc chưa được tạo."));
        }
        if (!sessionOtp.equals(otp)) {
            return ResponseEntity.badRequest().body(Map.of("ok", false, "message", "Mã OTP không chính xác."));
        }
        if (newPassword.length() < 6 || newPassword.length() > 64 || newPassword.contains(" ")) {
            return ResponseEntity.badRequest().body(Map.of("ok", false, "message", "Mật khẩu mới phải từ 6-64 ký tự và không chứa khoảng trắng."));
        }

        Account acc = accountRepository.findByUsername(sessionUser)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));
        acc.setPassword(newPassword);
        accountRepository.save(acc);

        session.removeAttribute("OTP_CODE");
        session.removeAttribute("OTP_USERNAME");
        session.removeAttribute("OTP_EXPIRES_AT");

        return ResponseEntity.ok(Map.of("ok", true, "message", "Đặt lại mật khẩu thành công trong SQL Server!"));
    }

}