package poly.edu.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import poly.edu.entity.Account;
import poly.edu.repository.AccountRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AccountRepository accountRepository;

    public Account login(String usernameOrEmail, String rawPassword) {
        Optional<Account> opt = accountRepository.findByUsername(usernameOrEmail.trim());
        if (opt.isEmpty()) {
            opt = accountRepository.findByEmailIgnoreCase(usernameOrEmail.trim());
        }
        if (opt.isEmpty()) {
            throw new IllegalArgumentException("Tên đăng nhập hoặc email không tồn tại.");
        }
        Account acc = opt.get();
        if (!Boolean.TRUE.equals(acc.getActive())) {
            throw new IllegalStateException("Tài khoản đang bị khóa hoặc chưa kích hoạt.");
        }
        if (!acc.getPassword().equals(rawPassword)) {
            throw new IllegalArgumentException("Mật khẩu không chính xác.");
        }
        return acc;
    }

    public Account registerCustomer(Account account) {
        if (accountRepository.existsByUsernameIgnoreCase(account.getUsername())) {
            throw new IllegalArgumentException("Username đã tồn tại.");
        }
        if (accountRepository.existsByEmailIgnoreCase(account.getEmail())) {
            throw new IllegalArgumentException("Email đã được sử dụng.");
        }
        account.setRole("CUSTOMER");
        account.setActive(true);
        return accountRepository.save(account);
    }
}