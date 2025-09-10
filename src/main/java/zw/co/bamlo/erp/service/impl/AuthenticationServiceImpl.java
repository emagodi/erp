package zw.co.bamlo.erp.service.impl;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zw.co.bamlo.erp.entities.User;
import zw.co.bamlo.erp.enums.TokenType;
import zw.co.bamlo.erp.exception.AuthenticationException;
import zw.co.bamlo.erp.exception.UserNotFoundException;
import zw.co.bamlo.erp.payload.request.AuthenticationRequest;
import zw.co.bamlo.erp.payload.request.MailBody;
import zw.co.bamlo.erp.payload.request.RegisterRequest;
import zw.co.bamlo.erp.payload.request.UserUpdateRequest;
import zw.co.bamlo.erp.payload.response.AuthenticationResponse;
import zw.co.bamlo.erp.repository.UserRepository;
import zw.co.bamlo.erp.service.AuthenticationService;
import zw.co.bamlo.erp.service.EmailService;
import zw.co.bamlo.erp.service.JwtService;
import zw.co.bamlo.erp.service.RefreshTokenService;

import java.util.HashSet;
import java.util.Optional;
import java.util.Random;
import java.util.Set;


@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AuthenticationServiceImpl implements AuthenticationService {

    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;
    private final EmailService emailService;

    @Value("${application.security.jwt.secret-key}")
    private String secretKey;

    @Override
    public AuthenticationResponse register(RegisterRequest request, String jwtToken) {
        Long companyId = 0L; // Default to 0

        // Trim JWT and remove "Bearer " if present
        if (jwtToken != null) {
            jwtToken = jwtToken.trim();

            if (jwtToken.startsWith("Bearer ")) {
                jwtToken = jwtToken.substring(7); // Remove "Bearer " prefix
            }
            log.info("Received JWT: {}", jwtToken);
        } else {
            log.info("No JWT provided; companyId will be set to default (0).");
        }

        // Extract company ID from JWT if available
        if (jwtToken != null && !jwtToken.isEmpty()) {
            try {
                String hexKey = secretKey;
                byte[] keyBytes = new byte[hexKey.length() / 2];
                for (int i = 0; i < keyBytes.length; i++) {
                    keyBytes[i] = (byte) ((Character.digit(hexKey.charAt(i * 2), 16) << 4)
                            + Character.digit(hexKey.charAt(i * 2 + 1), 16));
                }
                // Decode the JWT to extract the companyId
                Claims claims = Jwts.parser()
                        .setSigningKey(Keys.hmacShaKeyFor(keyBytes))
                        .parseClaimsJws(jwtToken)
                        .getBody();

                companyId = ((Number) claims.get("companyId")).longValue();
                log.info("Extracted companyId from JWT: {}", companyId);
            } catch (Exception e) {
                log.warn("Unable to extract companyId from JWT: {}", e.getMessage());
            }
        }

        // Create the user instance
        var user = User.builder()
                .firstname(request.getFirstname())
                .lastname(request.getLastname())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .department(request.getDepartment())
                .temporaryPassword(false)
                .build();

        // Save the user to the repository
        user = userRepository.save(user);
        log.info("User created with ID: {}, Email: {}", user.getId(), user.getEmail());

        // Prepare email content for account creation
        String subject = "TARLD Human Resources";
        String body = "Your account has been successfully created";
        MailBody mailBody = new MailBody(user.getEmail(), subject, body);
        emailService.sendSimpleMessage(mailBody);

        // Generate JWT token for the user
        var jwt = jwtService.generateToken(user);
        var refreshToken = refreshTokenService.createRefreshToken(user.getId());

        // Map user roles to authorities
        var roles = user.getRole().getAuthorities()
                .stream()
                .map(SimpleGrantedAuthority::getAuthority)
                .toList();

        // Build and return the AuthenticationResponse
        log.info("Returning AuthenticationResponse for user ID: {}", user.getId());
        return AuthenticationResponse.builder()
                .accessToken(jwt)
                .email(user.getEmail())
                .id(user.getId())
                .firstname(user.getFirstname())
                .lastname(user.getLastname())
                .refreshToken(refreshToken.getToken())
                .roles(roles)
                .department(user.getDepartment())
                .temporaryPassword(user.isTemporaryPassword())
                .tokenType(TokenType.BEARER.name())
                .message("User created successfully.")
                .build();
    }

    // Generate OTP method
    @Override
    public String generateOtp() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000); // Generate a 6-digit OTP
        return String.valueOf(otp);
    }


    @Override
    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        log.info("Starting authentication for identifier: {}", request.getEmail());

        User user;

        try {
            // Find the user by email
            Optional<User> optionalUser = userRepository.findByEmail(request.getEmail());

            if (!optionalUser.isPresent()) {
                log.error("User not found for identifier: {}", request.getEmail());
                throw new AuthenticationException("Invalid email or password");
            }

            user = optionalUser.get();
            log.info("Attempting to authenticate user: {}", user.getEmail());

            // Authenticate the user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(user.getEmail(), request.getPassword())
            );

        } catch (BadCredentialsException e) {
            log.error("Invalid credentials for identifier: {}", request.getEmail());
            throw new AuthenticationException("Invalid email or password");
        }

        log.info("Successfully authenticated user: {}", user.getEmail());



        // Generate JWT token for the user
        var jwt = jwtService.generateToken(user);
        var refreshToken = refreshTokenService.createRefreshToken(user.getId());

        // Map user roles to authorities
        var roles = user.getRole().getAuthorities()
                .stream()
                .map(SimpleGrantedAuthority::getAuthority)
                .toList();

        // Build and return the AuthenticationResponse
        return AuthenticationResponse.builder()
                .accessToken(jwt)
                .email(user.getEmail())
                .id(user.getId())
                .firstname(user.getFirstname())
                .lastname(user.getLastname())
                .refreshToken(refreshToken.getToken())
                .roles(roles)
                .department(user.getDepartment())
                .temporaryPassword(user.isTemporaryPassword())
                .tokenType(TokenType.BEARER.name())
                .message("Authentication successful.")
                .build();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }


    @Transactional
    public User updateUser(Long userId, UserUpdateRequest userUpdateRequest) {
        // Fetch the existing user
        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

        // Update user fields
        copyNonNullProperties(userUpdateRequest, existingUser);
        // Save the updated user
        return userRepository.save(existingUser);
    }

    public void copyNonNullProperties(Object source, Object target) {
        BeanWrapper src = new BeanWrapperImpl(source);
        Set<String> ignoreSet = new HashSet<>();

        for (java.beans.PropertyDescriptor pd : src.getPropertyDescriptors()) {
            Object srcValue = src.getPropertyValue(pd.getName());
            if (srcValue == null) {
                ignoreSet.add(pd.getName());
            }
        }

        // Add fields to ignore regardless of their value
        ignoreSet.add("roles");

        BeanUtils.copyProperties(source, target, ignoreSet.toArray(new String[0]));
    }

    public void changePassword(String email, String currentPassword, String newPassword) {
        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            // Validate the current password
            if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                throw new IllegalArgumentException("Invalid current password");
            }

            // Hash the new password
            user.setPassword(passwordEncoder.encode(newPassword));
            user.setTemporaryPassword(false);
            userRepository.save(user);
        } else {
            throw new IllegalArgumentException("User not found with the provided email");
        }
    }



}