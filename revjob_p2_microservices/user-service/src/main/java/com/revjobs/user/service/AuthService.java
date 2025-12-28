package com.revjobs.user.service;

import com.revjobs.common.dto.UserDTO;
import com.revjobs.common.exception.BadRequestException;
import com.revjobs.common.exception.UnauthorizedException;
import com.revjobs.user.dto.AuthResponse;
import com.revjobs.user.dto.LoginRequest;
import com.revjobs.user.dto.RegisterRequest;
import com.revjobs.user.model.Token;
import com.revjobs.user.model.TokenType;
import com.revjobs.user.model.User;
import com.revjobs.user.repository.TokenRepository;
import com.revjobs.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already exists");
        }

        User user = new User();
        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setActive(true);

        user = userRepository.save(user);

        String jwtToken = jwtService.generateToken(user);
        
        saveToken(user, jwtToken);
        
        return new AuthResponse(jwtToken, mapToDTO(user));
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail().trim().toLowerCase(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmail(request.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!user.getActive()) {
            throw new UnauthorizedException("Account is deactivated");
        }

        String jwtToken = jwtService.generateToken(user);
        
        revokeAllUserTokens(user);
        saveToken(user, jwtToken);
        
        return new AuthResponse(jwtToken, mapToDTO(user));
    }

    @Transactional
    public AuthResponse oauth2Login(String provider, String oauth2Id, String email, 
                                    String firstName, String lastName) {
        User user = userRepository.findByOauth2ProviderAndOauth2Id(provider, oauth2Id)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setEmail(email);
                    newUser.setFirstName(firstName);
                    newUser.setLastName(lastName);
                    newUser.setOauth2Provider(provider);
                    newUser.setOauth2Id(oauth2Id);
                    newUser.setPassword(passwordEncoder.encode("OAUTH2_" + System.currentTimeMillis()));
                    newUser.setActive(true);
                    return userRepository.save(newUser);
                });

        String jwtToken = jwtService.generateToken(user);
        
        revokeAllUserTokens(user);
        saveToken(user, jwtToken);
        
        return new AuthResponse(jwtToken, mapToDTO(user));
    }

    private void saveToken(User user, String jwtToken) {
        Token token = new Token();
        token.setUser(user);
        token.setToken(jwtToken);
        token.setTokenType(TokenType.JWT);
        token.setRevoked(false);
        token.setExpiresAt(LocalDateTime.now().plusHours(24));
        tokenRepository.save(token);
    }

    private void revokeAllUserTokens(User user) {
        var validTokens = tokenRepository.findByUserAndRevokedFalse(user);
        if (validTokens.isEmpty()) return;
        
        validTokens.forEach(token -> token.setRevoked(true));
        tokenRepository.saveAll(validTokens);
    }

    public String generateOTP(String email) {
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new BadRequestException("No account found with this email address"));
        
        String otp = String.format("%06d", (int)(Math.random() * 1000000));
        
        // Store OTP in token table with 5 minute expiry
        Token otpToken = new Token();
        otpToken.setUser(user);
        otpToken.setToken(otp);
        otpToken.setTokenType(TokenType.OTP);
        otpToken.setRevoked(false);
        otpToken.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        tokenRepository.save(otpToken);
        
        return otp;
    }
    
    public boolean verifyOTP(String email, String otp) {
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElse(null);
        
        if (user == null) return false;
        
        return tokenRepository.findByUserAndTokenAndTokenTypeAndRevokedFalse(user, otp, TokenType.OTP)
                .filter(token -> token.getExpiresAt().isAfter(LocalDateTime.now()))
                .isPresent();
    }
    
    @Transactional
    public void resetPassword(String email, String newPassword) {
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new BadRequestException("No account found with this email address"));
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        // Revoke all OTP tokens for this user
        var otpTokens = tokenRepository.findByUserAndTokenTypeAndRevokedFalse(user, TokenType.OTP);
        otpTokens.forEach(token -> token.setRevoked(true));
        tokenRepository.saveAll(otpTokens);
    }

    private UserDTO mapToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole().name());
        dto.setActive(user.getActive());
        return dto;
    }
}

