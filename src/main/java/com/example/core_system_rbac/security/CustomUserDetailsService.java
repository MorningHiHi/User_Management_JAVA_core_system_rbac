package com.example.core_system_rbac.security;

import com.example.core_system_rbac.entities.User;
import com.example.core_system_rbac.repositories.IUserRepository;
import com.example.core_system_rbac.services.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final IUserRepository userRepository;
    private final PermissionService permissionService; // Service chứa hàm lấy Set<String> code

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Tìm user theo email và đảm bảo chưa bị xóa mềm
        User user = userRepository.findByEmailAndIsDeletedFalse(email)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy User với email: " + email));

        // Ánh xạ Roles của user thành GrantedAuthority của Spring Security
        Set<SimpleGrantedAuthority> authorities = new HashSet<>();

        // 1. Nạp danh sách Roles (để dùng hasRole('ADMIN') nếu cần)
        user.getUserRoles().forEach(ur ->
                authorities.add(new SimpleGrantedAuthority("ROLE_" + ur.getRole().getRoleCode()))
        );

//        // 2. Nạp danh sách Permission codes từ DB (ví dụ: USER:READ, ORDER:CANCEL...)
//        permissionService.getPermissionsByUserId(user.getId()).forEach(code ->
//                authorities.add(new SimpleGrantedAuthority(code))
//        );

        boolean isSystemAdmin = user.getUserRoles().stream()
                .anyMatch(ur -> Boolean.TRUE.equals(ur.getRole().getIsSystem()));

        Set<String> permissionCodes = isSystemAdmin
                ? permissionService.getAllPermissions()           // Lấy toàn bộ code trong bảng permissions
                : permissionService.getPermissionsByUserId(user.getId()); // Lấy đúng quyền được gán trong role_permissions

        permissionCodes.forEach(code ->
                authorities.add(new SimpleGrantedAuthority(code))
        );

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail()) // Hệ thống dùng Email làm tài khoản
                .password(user.getPassword())
                .authorities(authorities)
                .disabled(!user.getIsActive())
                .build();
    }
}