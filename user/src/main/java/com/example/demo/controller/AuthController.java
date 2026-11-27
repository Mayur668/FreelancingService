package com.example.demo.controller;
import com.example.demo.dto.ApiResponse;
import com.example.demo.dto.auth.*;
import com.example.demo.entity.RefreshToken;
import com.example.demo.entity.UserEntity;
import com.example.demo.exception.InvalidCredentialException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.RefreshTokenRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtUtil;
import com.example.demo.service.RefreshTokenService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    
    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenService refreshTokenService;


    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request)
    {
        if(userRepository.findByUsername(request.getUserName()).isPresent())
        {
            return new ResponseEntity<>("UserName already exist", HttpStatus.OK);
        }

        UserEntity user=UserEntity.builder()
                        .username(request.getUserName())
                        .password(passwordEncoder.encode(request.getPassword()))
                        .role(request.getRole())
                        .active(true)
                        .build();

        userRepository.save(user);

        return new ResponseEntity<>("User Register successfully",HttpStatus.OK);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response)
    {

        System.out.println("it is entering here");
        UserEntity user=userRepository.findByUsername(request.getUserName())
                .orElseThrow(()->new InvalidCredentialException("Invalid UserName"));

        if(!passwordEncoder.matches(request.getPassword(),user.getPassword()))
        {
            throw new InvalidCredentialException(("Invalid password"));
        }

        String accessToken= jwtUtil.generateToken(user.getUsername(),user.getRole());

        RefreshToken refreshToken=refreshTokenService.createRefreshToken(user);

        Cookie cookie=new Cookie(
                "refreshToken",refreshToken.getToken()
        );

        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(7*24*60*60);

        response.addCookie(cookie);

        System.out.println("cookies checked");

        return new ResponseEntity<>(new ApiResponse<>(true,"Login Successfull",new LoginResponse(accessToken)),HttpStatus.OK);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refreshToken(HttpServletRequest request,HttpServletResponse response)
    {
       String refreshToken=null;

        for(Cookie cookie: request.getCookies())
        {
            if("refreshToken".equals(cookie.getName()))
            {
                refreshToken= cookie.getValue();
            }
        }

        if(refreshToken==null)
        {
            throw new ResourceNotFoundException("Refresh Token is missing");
        }

        RefreshToken oldTokenEntity=refreshTokenRepository.findByToken(refreshToken).orElseThrow(()->new InvalidCredentialException("Invalid refresh Token"));

        refreshTokenService.verifyExpiration(oldTokenEntity);
        UserEntity user=oldTokenEntity.getUser();

        refreshTokenRepository.delete(oldTokenEntity);

        RefreshToken newRefreshToken=refreshTokenService.createRefreshToken(oldTokenEntity.getUser());

        Cookie cookie=new Cookie("refreshToken", newRefreshToken.getToken());
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(7*24*60*60);
        response.addCookie(cookie);

        String newAccessToken=jwtUtil.generateToken(oldTokenEntity.getUser().getUsername(),oldTokenEntity.getUser().getRole());

        return new ResponseEntity<>(new ApiResponse<>(true,"refresh token generated successfully",new LoginResponse(newAccessToken)),HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletRequest request,HttpServletResponse response)
    {
        String refreshToken=null;
        if(request.getCookies()!=null)
        {
            for(Cookie cookie: request.getCookies())
            {
                if("refreshToken".equals(cookie.getName()))
                {
                    refreshToken=cookie.getValue();
                }
            }
        }
        if(refreshToken!=null)
        {
            refreshTokenRepository.findByToken(refreshToken).ifPresent(refreshTokenRepository::delete);
        }
        Cookie cookie=new Cookie("refreshToken",null);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);

        response.addCookie(cookie);
        return ResponseEntity.ok("Logged out successfully");
    }

}
