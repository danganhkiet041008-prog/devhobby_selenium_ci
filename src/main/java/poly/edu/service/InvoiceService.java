package poly.edu.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import poly.edu.dto.CartItemDto;
import poly.edu.entity.*;
import poly.edu.repository.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceDetailRepository invoiceDetailRepository;
    private final ProductRepository productRepository;
    private final StaffRepository staffRepository;
    private final AccountRepository accountRepository;

    @Transactional
    public Invoice createFromCart(Account currentUser, List<CartItemDto> cartItems,
                                  String shippingAddress, String note, boolean paid) {
        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalStateException("Giỏ hàng đang trống.");
        }
        Account managedAccount = accountRepository.findById(currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));

        Staff fallbackStaff = staffRepository.findByActiveTrue().stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Không có nhân viên khả dụng."));

        Invoice invoice = new Invoice();
        invoice.setAccount(managedAccount);
        invoice.setUsername(managedAccount.getUsername());
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setStatus("NEW");
        invoice.setShippingAddress(shippingAddress);
        invoice.setNote(note);

        List<InvoiceDetail> details = new ArrayList<>();
        for (CartItemDto item : cartItems) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Sản phẩm không tồn tại: " + item.getProductId()));

            if (product.getStockQuantity() < item.getQuantity()) {
                throw new IllegalArgumentException("Sản phẩm \"" + product.getName() + "\" không đủ tồn kho.");
            }
            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            productRepository.save(product);

            Staff staff = (item.getStaffId() != null)
                    ? staffRepository.findById(item.getStaffId()).orElse(fallbackStaff)
                    : fallbackStaff;

            InvoiceDetail detail = new InvoiceDetail();
            detail.setInvoice(invoice);
            detail.setProduct(product);
            detail.setStaff(staff);
            detail.setPrice(product.getPrice());
            detail.setQuantity(item.getQuantity());
            detail.setDeliveryDate(
                    item.getDeliveryDate() != null ? item.getDeliveryDate() : LocalDate.now().plusDays(2));
            detail.setDeliverySlot(item.getDeliverySlot() != null ? item.getDeliverySlot() : "09:00 - 11:00");
            detail.setPaid(paid);
            details.add(detail);
        }

        invoice.setInvoiceDetails(details);
        Invoice saved = invoiceRepository.save(invoice);
        invoiceDetailRepository.saveAll(details);
        return saved;
    }

    @Transactional
    public void cancelInvoice(Long invoiceId, Account currentUser) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hóa đơn #" + invoiceId));

        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentUser.getRole());
        boolean isOwner = invoice.getUsername().equalsIgnoreCase(currentUser.getUsername());
        if (!isAdmin && !isOwner) {
            throw new SecurityException("Bạn không có quyền hủy hóa đơn này.");
        }
        if ("DONE".equalsIgnoreCase(invoice.getStatus()) || "CANCELLED".equalsIgnoreCase(invoice.getStatus())) {
            throw new IllegalStateException("Không thể hủy hóa đơn ở trạng thái " + invoice.getStatus());
        }

        for (InvoiceDetail d : invoiceDetailRepository.findByInvoice_Id(invoice.getId())) {
            Product p = d.getProduct();
            p.setStockQuantity(p.getStockQuantity() + d.getQuantity());
            productRepository.save(p);
        }

        invoice.setStatus("CANCELLED");
        invoiceRepository.save(invoice);
    }
}