package daijava.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serializable;
import java.util.*;

@Getter
@Setter
@Entity
@Table(name = "tbl_user")
public class UserEntity extends AbstractEntity<Long> implements UserDetails, Serializable {

    @Column(name = "full_name", length = 255)
    private String fullName;
    @Column(name = "email", unique = true, nullable = false, length = 255)
    private String email;
    @Column(name = "phone", length = 15)
    private String phone;
    @Column(name = "username", unique = true, nullable = false, length = 255)
    private String username;
    @Column(name = "password", nullable = false, length = 255)
    private String password;
    // ADMIN hoặc MANAGER — lưu trực tiếp để đơn giản
    @Column(name = "role", nullable = false, length = 50)
    private String role;
    @Column(name = "is_active")
    private boolean active = true;
    // Nếu là MANAGER, họ quản lý những Building nào
    @OneToMany(mappedBy = "manager", fetch = FetchType.LAZY)
    private Set<Building> buildings = new HashSet<>();
    // === Implements UserDetails (Spring Security yêu cầu) ===
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Spring Security dùng "Authority" để kiểm tra quyền
        // Ví dụ: role = "ADMIN" → authority = "ADMIN"
        return List.of(new SimpleGrantedAuthority(role));
    }
    @Override
    public boolean isAccountNonExpired() { return true; }
    @Override
    public boolean isAccountNonLocked() { return true; }
    @Override
    public boolean isCredentialsNonExpired() { return true; }
    @Override
    public boolean isEnabled() {
        return this.active;  // Chỉ cho đăng nhập nếu tài khoản đang active
    }

}
