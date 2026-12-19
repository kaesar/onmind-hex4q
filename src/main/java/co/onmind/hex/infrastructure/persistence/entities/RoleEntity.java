package co.onmind.hex.infrastructure.persistence.entities;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;

@Entity
@Table(name = "roles", uniqueConstraints = {
    @UniqueConstraint(columnNames = "name", name = "uk_role_name")
})
public class RoleEntity extends PanacheEntityBase {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    
    @Column(nullable = false, length = 100)
    public String name;
    
    @Column(name = "created_at", nullable = false)
    public LocalDateTime createdAt;
    
    public static Optional<RoleEntity> findByName(String name) {
        return find("name", name).firstResultOptional();
    }
    
    public static List<RoleEntity> findByNameContainingIgnoreCase(String pattern) {
        return list("lower(name) like lower(?1)", "%" + pattern + "%");
    }

    public static boolean existsByName(String name) {
        return count("name", name) > 0;
    }
}
