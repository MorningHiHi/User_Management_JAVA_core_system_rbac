package com.example.core_system_rbac.services;

import com.example.core_system_rbac.dtos.request.LoginRequest;
import com.example.core_system_rbac.dtos.response.AuthResponse;
import com.example.core_system_rbac.dtos.response.UserResponse;
import com.example.core_system_rbac.entities.RefreshToken;
import com.example.core_system_rbac.entities.User;
import com.example.core_system_rbac.exceptions.GlobalExceptionHandler;
import com.example.core_system_rbac.mappers.UserMapper;
import com.example.core_system_rbac.repositories.IUserRepository;
import com.example.core_system_rbac.security.CustomUserDetailsService;
import com.example.core_system_rbac.utils.JwtUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
//@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final RefreshTokenService refreshTokenService;
    private final UserMapper userMapper; // Hoặc hàm map User -> UserResponse
    private final NotificationService notificationService;
    private final GlobalExceptionHandler globalExceptionHandler;
    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public AuthResponse login(LoginRequest request) {
//        // 1. Xác thực và lấy luôn principal (chỉ tốn 1 query DB)
//        Authentication authentication = authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
//        );
//
//        // Giả sử CustomUserDetails chứa entity User bên trong
//        CustomUserDetailsService userDetails = (CustomUserDetailsService) authentication.getPrincipal();
//        UserDetails user = userDetails.getUser();
//
//        // 2. Sinh Access Token & Refresh Token từ user đã có sẵn
//        String jwtToken = jwtUtils.generateToken(userDetails);
//        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);
//
//        // 3. Map trực tiếp sang DTO, không gọi lại userService.getUserByEmail()
//        UserResponse userResponse = userMapper.toUserResponse(user);
//
//        // 4. Gửi thông báo an toàn (nên gắn @Async trên method notifyAdmin)
//        try {
//            notificationService.notifyAdmin(userDetails.getUsername());
//        } catch (Exception ex) {
//            log.warn("Không thể gửi thông báo login cho admin: {}", ex.getMessage());
//        }
//
//        return AuthResponse.builder()
//                .token(jwtToken)
//                .refreshToken(refreshToken.getToken())
//                .type("Bearer")
//                .user(userResponse)
//                .build();
        User account = userRepository.findByEmailAndIsDeletedFalse(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Email không đúng"));
        if (passwordEncoder.matches((CharSequence) request.getPassword(), account.getPassword())) {
            String jwtToken = jwtUtils.generateToken(account.getEmail(), account.getUserRoles().toString());
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(account.getId());
            UserResponse userResponse = userMapper.toResponse(account);
            return AuthResponse.builder()
                .token(jwtToken)
                .refreshToken(refreshToken.getToken())
                .type("Bearer")
                .user(userResponse)
                .build();
        }else {
            throw new DisabledException("Account is disabled");
        }

    }
}
