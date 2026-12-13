package poly.edu.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "Invoices")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = { "account", "invoiceDetails" })
@EqualsAndHashCode(of = "id")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "AccountId", nullable = false)
    private Account account;

    @Column(name = "Username", length = 50, nullable = false)
    private String username;

    @Column(name = "InvoiceDate", nullable = false)
    private LocalDate invoiceDate = LocalDate.now();

    @Column(name = "Status", length = 30, nullable = false)
    private String status = "NEW"; // NEW, CONFIRMED, DONE, CANCELLED

    @Column(name = "ShippingAddress", length = 255)
    private String shippingAddress;

    @Column(name = "Note", length = 255)
    private String note;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<InvoiceDetail> invoiceDetails;
}
