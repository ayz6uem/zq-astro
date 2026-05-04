package com.zqastro.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zqastro.common.exception.BusinessException;
import com.zqastro.dao.mapper.UserMapper;
import com.zqastro.entity.User;
import com.zqastro.entity.dto.LoginDTO;
import com.zqastro.entity.dto.JwtResponseDTO;
import com.zqastro.entity.dto.RegisterDTO;
import com.zqastro.service.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public void register(RegisterDTO dto) {
        User existingUser = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, dto.getUsername())
                        .eq(User::getDeleted, 0)
        );

        if (existingUser != null) {
            throw new BusinessException("用户名已存在");
        }

        existingUser = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getEmail, dto.getEmail())
                        .eq(User::getDeleted, 0)
        );

        if (existingUser != null) {
            throw new BusinessException("邮箱已被注册");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        user.setEnabled(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setDeleted(0);

        userMapper.insert(user);
    }

    public JwtResponseDTO login(LoginDTO dto) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, dto.getUsername())
                        .eq(User::getDeleted, 0)
        );

        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        if (user.getEnabled() == null || !user.getEnabled()) {
            throw new BusinessException("账户已被禁用");
        }

        String token = jwtService.generateToken(user.getId(), user.getUsername());

        return new JwtResponseDTO(
                token,
                "Bearer",
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getNickname()
        );
    }

    public User getById(Long id) {
        return userMapper.selectById(id);
    }
}
