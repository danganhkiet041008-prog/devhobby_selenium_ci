package poly.edu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import poly.edu.dto.CategoryRevenueStat;
import poly.edu.entity.InvoiceDetail;
import java.util.List;

public interface InvoiceDetailRepository extends JpaRepository<InvoiceDetail, Long> {

    // Truy vấn theo quan hệ trên chi tiết hóa đơn
    List<InvoiceDetail> findByInvoice_Id(Long invoiceId);

    List<InvoiceDetail> findByInvoice_UsernameOrderByDeliveryDateDesc(String username);

    @Query("""
            SELECT d FROM InvoiceDetail d
            WHERE d.product.category.id = :categoryId
              AND d.staff.id = :staffId
            """)
    List<InvoiceDetail> findByCategoryAndStaff(
            @Param("categoryId") String categoryId,
            @Param("staffId") Integer staffId);

    // Báo cáo GROUP BY + COUNT, SUM, AVG, MAX, MIN
    @Query("""
            SELECT new poly.edu.dto.CategoryRevenueStat(
                c.id,
                c.name,
                COUNT(d.id),
                COALESCE(SUM(d.quantity), 0L),
                COALESCE(SUM(d.price * d.quantity), 0.0),
                COALESCE(AVG(d.price), 0.0),
                COALESCE(MAX(d.price), 0.0),
                COALESCE(MIN(d.price), 0.0)
            )
            FROM InvoiceDetail d
            JOIN d.invoice inv
            JOIN d.product p
            JOIN p.category c
            WHERE inv.status <> 'CANCELLED'
            GROUP BY c.id, c.name
            ORDER BY SUM(d.price * d.quantity) DESC
            """)
    List<CategoryRevenueStat> getRevenueStatsByCategory();
}