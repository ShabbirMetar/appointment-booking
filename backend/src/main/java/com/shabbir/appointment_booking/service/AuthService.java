package com.shabbir.appointment_booking.service;

import com.shabbir.appointment_booking.dto.*;
import com.shabbir.appointment_booking.entity.OtpToken;
import com.shabbir.appointment_booking.entity.User;
import com.shabbir.appointment_booking.enums.OtpType;
import com.shabbir.appointment_booking.enums.Role;
import com.shabbir.appointment_booking.exception.*;
import com.shabbir.appointment_booking.repository.OtpTokenRepository;
import com.shabbir.appointment_booking.repository.UserRepository;
import com.shabbir.appointment_booking.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OtpTokenRepository otpTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private EmailService emailService;

    // ─── REGISTER ────────────────────────────────────────────────

    @Transactional
    public void register(RegisterRequest request) {

        // 1 — validate email domain
        if (!request.getEmail().endsWith(/*"@sot.pdpu.ac.in"*/"@gmail.com")) {
            throw new InvalidEmailDomainException(
                    "Only @sot.pdpu.ac.in email addresses are allowed"
            );
        }

        // 2 — check duplicates
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "Email already registered"
            );
        }
        if (userRepository.existsByEnrollmentNumber(
                request.getEnrollmentNumber())) {
            throw new DuplicateResourceException(
                    "Enrollment number already registered"
            );
        }
        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new DuplicateResourceException(
                    "Phone number already registered"
            );
        }

        // 3 — build and save user
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.STUDENT)
                .enrollmentNumber(request.getEnrollmentNumber())
                .department(request.getDepartment())
                .year(request.getYear())
                .phoneNumber(request.getPhoneNumber())
                .isVerified(false)
                .failedLoginAttempts(0)
                .build();

        userRepository.save(user);

        // 4 — generate and send OTP
        String otp = generateOtp();
        saveOtp(user, otp, OtpType.REGISTRATION);
        emailService.sendOtpEmail(
                user.getEmail(), user.getName(), otp, "Email Verification"
        );
    }

    // ─── VERIFY OTP ──────────────────────────────────────────────

    @Transactional
    public void verifyOtp(VerifyOtpRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        OtpToken otpToken = otpTokenRepository
                .findTopByUser_IdAndTypeAndIsUsedFalseOrderByCreatedAtDesc(
                        user.getId(), request.getType()
                )
                .orElseThrow(() ->
                        new InvalidOtpException("No valid OTP found. Please request a new one.")
                );

        // check expiry
        if (otpToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new InvalidOtpException("OTP has expired. Please request a new one.");
        }

        // check code
        if (!otpToken.getOtpCode().equals(request.getOtpCode())) {
            throw new InvalidOtpException("Invalid OTP. Please try again.");
        }

        // mark OTP as used
        otpToken.setUsed(true);
        otpTokenRepository.save(otpToken);

        // if registration OTP — verify the account
        if (request.getType() == OtpType.REGISTRATION) {
            user.setVerified(true);
            userRepository.save(user);
        }

        // if login OTP — reset failed attempts and unlock
        if (request.getType() == OtpType.LOGIN) {
            user.setFailedLoginAttempts(0);
            user.setAccountLockedUntil(null);
            userRepository.save(user);
        }

        // cleanup all OTPs for this user of this type
        otpTokenRepository.deleteAllByUser_IdAndType(
                user.getId(), request.getType()
        );
    }

    // ─── LOGIN ───────────────────────────────────────────────────

    @Transactional
    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Invalid email or password")
                );

        // check verified
        if (!user.isVerified()) {
            throw new AccountNotVerifiedException(
                    "Please verify your email before logging in"
            );
        }

        // check locked
        if (user.getAccountLockedUntil() != null &&
                user.getAccountLockedUntil().isAfter(LocalDateTime.now())) {
            throw new AccountLockedException(
                    "Account is locked. An OTP has been sent to your email."
            );
        }

        // check password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            handleFailedLogin(user);
            throw new ResourceNotFoundException("Invalid email or password");
        }

        // reset failed attempts on success
        user.setFailedLoginAttempts(0);
        user.setAccountLockedUntil(null);
        userRepository.save(user);

        // generate JWT
        UserDetails userDetails =
                userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        return LoginResponse.builder()
                .token(token)
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }

    // ─── RESEND OTP ──────────────────────────────────────────────

    @Transactional
    public void resendOtp(ResendOtpRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        // delete old OTPs
        otpTokenRepository.deleteAllByUser_IdAndType(
                user.getId(), request.getType()
        );

        // generate and send new OTP
        String otp = generateOtp();
        saveOtp(user, otp, request.getType());

        String purpose = request.getType() == OtpType.REGISTRATION
                ? "Email Verification" : "Login Verification";

        emailService.sendOtpEmail(user.getEmail(), user.getName(), otp, purpose);
    }

    // ─── PRIVATE HELPERS ─────────────────────────────────────────

    private void handleFailedLogin(User user) {
        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);

        if (attempts >= 5) {
            // lock account and send OTP
            user.setAccountLockedUntil(LocalDateTime.now().plusMinutes(30));
            userRepository.save(user);

            String otp = generateOtp();
            saveOtp(user, otp, OtpType.LOGIN);
            emailService.sendOtpEmail(
                    user.getEmail(), user.getName(), otp, "Account Unlock"
            );
        } else {
            userRepository.save(user);
        }
    }

    private String generateOtp() {
        return String.format("%06d",
                new Random().nextInt(999999)
        );
    }

    private void saveOtp(User user, String otp, OtpType type) {
        OtpToken otpToken = OtpToken.builder()
                .user(user)
                .otpCode(otp)
                .type(type)
                .expiresAt(LocalDateTime.now().plusMinutes(10))
                .isUsed(false)
                .build();
        otpTokenRepository.save(otpToken);
    }
}