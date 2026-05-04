package com.zqastro.web.controller;

import com.zqastro.common.result.Result;
import com.zqastro.entity.dto.LoginDTO;
import com.zqastro.entity.dto.JwtResponseDTO;
import com.zqastro.entity.dto.RegisterDTO;
import com.zqastro.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "认证管理", description = "用户认证相关接口")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return Result.success();
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<JwtResponseDTO> login(@Valid @RequestBody LoginDTO dto) {
        JwtResponseDTO response = userService.login(dto);
        return Result.success(response);
    }
}
