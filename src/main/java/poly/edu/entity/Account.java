package poly.edu.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "Accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = { "password", "invoices" })
@EqualsAndHashCode(of = "id")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @Column(name = "Username", length = 50, nullable = false, unique = true)
    private String username;

    @Column(name = "Password", length = 100, nullable = false)
    private String password;

    @Column(name = "Fullname", length = 100, nullable = false)
    private String fullname;

    @Column(name = "Email", length = 100, nullable = false, unique = true)
    private String email;

    @Column(name = "Phone", length = 20)
    private String phone;

    @Column(name = "Role", length = 20, nullable = false)
    private String role; // ADMIN hoặc CUSTOMER

    @Column(name = "Active", nullable = false)
    private Boolean active = true;

    @OneToMany(mappedBy = "account", fetch = FetchType.LAZY)
    private List<Invoice> invoices;
}
