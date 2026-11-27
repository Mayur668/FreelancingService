package com.example.demo.controller;

import com.example.demo.dto.ApiResponse;
import com.example.demo.dto.auth.LoginRequest;
import com.example.demo.dto.auth.LoginResponse;
import com.example.demo.dto.auth.RegisterRequest;
import com.example.demo.entity.DemoRefreshToken;
import com.example.demo.entity.RefreshToken;
import com.example.demo.entity.UserEntity;
import com.example.demo.exception.InvalidCredentialException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.DemoRefreshTokenRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtUtil;
import com.example.demo.service.DemoRefreshTokenService;
import com.example.demo.service.RefreshTokenService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/auth/demoApiAuth")
@RequiredArgsConstructor
@RestController
public class DemoAuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final DemoRefreshTokenService refreshTokenService;
    private final DemoRefreshTokenRepository demoRefreshTokenRepository;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest registerRequest)
    {
        if(userRepository.findByUsername(registerRequest.getUserName()).isPresent())
        {
            return new ResponseEntity<>("username already exist", HttpStatus.OK);
        }

        UserEntity userEntity=UserEntity.builder()
                .username(registerRequest.getUserName())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .role(registerRequest.getRole())
                .active(true)
                .build();

        userRepository.save(userEntity);
        return  ResponseEntity.ok("user registered successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response)
    {
        UserEntity user=userRepository.findByUsername(request.getUserName()).orElseThrow(()->new InvalidCredentialException("username is not valid"));

        if(passwordEncoder.matches(request.getPassword(), user.getPassword()))
        {
             throw new InvalidCredentialException("user name is not valid");
        }

        String accessToken=jwtUtil.generateToken(user.getUsername(),user.getRole());

        DemoRefreshToken refreshToken=refreshTokenService.createRefreshToken(user);

        Cookie cookie=new Cookie(
                "refreshToken", refreshToken.getToken()
        );

        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setSecure(true);
        cookie.setMaxAge(7*24*60*60);
        response.addCookie(cookie);

        return new ResponseEntity<>(new ApiResponse(true,"login successfull",new LoginResponse(refreshToken.getToken())), HttpStatus.OK);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refresh(HttpServletRequest request,HttpServletResponse response)
    {
        String refreshToken="";

        for(Cookie cookie:request.getCookies())
        {
            if("refreshToken".equals(cookie.getName()))
            {
                refreshToken=cookie.getValue();
            }
        }

        if(refreshToken==null)
        {
            throw new ResourceNotFoundException("refresh token is missing");
        }

         DemoRefreshToken oldTokenEntity=demoRefreshTokenRepository.findByToken(refreshToken).orElseThrow(()->new ResourceNotFoundException("Records not found"));
         refreshTokenService.verifyExpiration(oldTokenEntity);
         UserEntity user=oldTokenEntity.getUser();
         demoRefreshTokenRepository.deleteByUser(user);

        DemoRefreshToken newRefreshToken=refreshTokenService.createRefreshToken(user);
        Cookie cookie=new Cookie("refreshToken",newRefreshToken.getToken());
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(7*24*60*60);
        response.addCookie(cookie);

        String accessToken=jwtUtil.generateToken(user.getUsername(), user.getRole());
        return new ResponseEntity<>(new ApiResponse<>(true,"refresh successfully",new LoginResponse(accessToken)),HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<LoginResponse>> logout(HttpServletRequest request, HttpServlet Response)
    {
        String refreshToken=null;
        for(Cookie cookies:request.getCookies())
        {
            if("refreshToken".equals(cookies.getName()))
            {
                refreshToken=cookies.getValue();
            }
        }

        if(refreshToken!=null)
        {
            demoRefreshTokenRepository.findByToken(refreshToken).ifPresent(demoRefreshTokenRepository::delete);
        }
        Cookie cookie=new Cookie("refreshToken",null);

        cookie.setMaxAge(0);
        cookie.setPath("/");
        cookie.setSecure(true);
        cookie.setHttpOnly(true);
        return ResponseEntity.ok(new ApiResponse<>(true,"log out successfully",null));
    }


}
