package poly.edu.service;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import poly.edu.dto.CartItemDto;
import poly.edu.entity.Product;
import poly.edu.entity.Staff;
import poly.edu.repository.ProductRepository;
import poly.edu.repository.StaffRepository;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CartService {

    public static final String CART_SESSION_KEY = "SESSION_CART_ITEMS";

    private final ProductRepository productRepository;
    private final StaffRepository staffRepository;

    public List<CartItemDto> getItems(HttpSession session) {
        Object raw = session.getAttribute(CART_SESSION_KEY);
        if (raw instanceof List<?> list) {
            List<CartItemDto> result = new ArrayList<>();
            for (Object o : list) {
                if (o instanceof CartItemDto item) {
                    result.add(item);
                }
            }
            return result;
        }
        List<CartItemDto> fresh = new ArrayList<>();
        session.setAttribute(CART_SESSION_KEY, fresh);
        return fresh;
    }

    public int getTotalQuantity(HttpSession session) {
        return getItems(session).stream()
                .mapToInt(item -> item.getQuantity() != null ? item.getQuantity() : 0)
                .sum();
    }

    public double getTotalAmount(HttpSession session) {
        return getItems(session).stream()
                .mapToDouble(item -> item.getSubtotal() != null ? item.getSubtotal() : 0.0)
                .sum();
    }

    public void addProduct(HttpSession session, Integer productId, int quantity) {
        if (quantity < 1) {
            quantity = 1;
        }
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm ID: " + productId));

        List<CartItemDto> items = getItems(session);
        for (CartItemDto existing : items) {
            if (Objects.equals(existing.getProductId(), product.getId())) {
                existing.setQuantity(existing.getQuantity() + quantity);
                existing.setPrice(product.getPrice());
                session.setAttribute(CART_SESSION_KEY, items);
                return;
            }
        }

        Staff defaultStaff = staffRepository.findByActiveTrue().stream().findFirst().orElse(null);
        CartItemDto newItem = new CartItemDto(
                product.getId(),
                product.getName(),
                product.getImage(),
                product.getPrice(),
                quantity,
                defaultStaff != null ? defaultStaff.getId() : null,
                defaultStaff != null ? defaultStaff.getFullName() : "Nhân viên DEV HOBBY",
                LocalDate.now().plusDays(2),
                "09:00 - 11:00");
        items.add(newItem);
        session.setAttribute(CART_SESSION_KEY, items);
    }

    public void updateItem(HttpSession session, Integer productId, Integer quantity,
                           Integer staffId, LocalDate deliveryDate, String deliverySlot) {
        List<CartItemDto> items = getItems(session);
        for (Iterator<CartItemDto> it = items.iterator(); it.hasNext();) {
            CartItemDto item = it.next();
            if (Objects.equals(item.getProductId(), productId)) {
                if (quantity != null && quantity <= 0) {
                    it.remove();
                } else {
                    if (quantity != null) {
                        item.setQuantity(quantity);
                    }
                    if (staffId != null) {
                        staffRepository.findById(staffId).ifPresent(st -> {
                            item.setStaffId(st.getId());
                            item.setStaffName(st.getFullName());
                        });
                    }
                    if (deliveryDate != null) {
                        item.setDeliveryDate(deliveryDate);
                    }
                    if (deliverySlot != null && !deliverySlot.isBlank()) {
                        item.setDeliverySlot(deliverySlot);
                    }
                }
                break;
            }
        }
        session.setAttribute(CART_SESSION_KEY, items);
    }

    public void removeItem(HttpSession session, Integer productId) {
        List<CartItemDto> items = getItems(session);
        items.removeIf(item -> Objects.equals(item.getProductId(), productId));
        session.setAttribute(CART_SESSION_KEY, items);
    }

    public void clear(HttpSession session) {
        session.setAttribute(CART_SESSION_KEY, new ArrayList<CartItemDto>());
    }
}