package poly.edu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import poly.edu.entity.Invoice;
import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    List<Invoice> findByAccount_IdOrderByInvoiceDateDesc(Integer accountId);

    List<Invoice> findByUsernameOrderByInvoiceDateDesc(String username);

    List<Invoice> findByStatusOrderByInvoiceDateDesc(String status);

    @Query("""
            SELECT i.username,
                   MAX(i.account.fullname),
                   COUNT(DISTINCT i.id),
                   COALESCE(SUM(d.price * d.quantity), 0)
            FROM Invoice i
            JOIN i.invoiceDetails d
            WHERE i.status <> 'CANCELLED'
            GROUP BY i.username
            ORDER BY COALESCE(SUM(d.price * d.quantity), 0) DESC
            """)
    List<Object[]> findTopVipCustomers();
}