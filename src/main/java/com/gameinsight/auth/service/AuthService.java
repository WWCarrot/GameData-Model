package com.gameinsight.auth.service;

import com.gameinsight.auth.dto.AuthRequest;
import com.gameinsight.auth.vo.AuthResponse;
import com.gameinsight.auth.vo.UserResponse;
import com.gameinsight.common.exception.ConflictException;
import com.gameinsight.common.exception.UnauthorizedException;
import com.gameinsight.security.JwtService;
import com.gameinsight.user.domain.User;
import com.gameinsight.user.mapper.UserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

import static com.gameinsight.statistics.service.StatisticsService.OVERVIEW_CACHE;

@Service
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    @CacheEvict(value = OVERVIEW_CACHE, allEntries = true)
    public AuthResponse register(AuthRequest request) {
        String username = normalizeUsername(request.username());
        if (userMapper.findByUsername(username) != null) {
            throw new ConflictException("username already exists");
        }

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole("USER");
        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException exception) {
            throw new ConflictException("username already exists");
        }
        return toResponse(user);
    }

    public AuthResponse login(AuthRequest request) {
        User user = userMapper.findByUsername(normalizeUsername(request.username()));
        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("invalid username or password");
        }
        return toResponse(user);
    }

    private String normalizeUsername(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }

    private AuthResponse toResponse(User user) {
        return new AuthResponse(
                jwtService.createToken(user),
                "Bearer",
                jwtService.getExpirationSeconds(),
                new UserResponse(user.getId(), user.getUsername(), user.getRole())
        );
    }
}
