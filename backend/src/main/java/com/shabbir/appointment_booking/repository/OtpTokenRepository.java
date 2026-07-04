package com.shabbir.appointment_booking.repository;

import com.shabbir.appointment_booking.entity.OtpToken;
import com.shabbir.appointment_booking.enums.OtpType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OtpTokenRepository extends JpaRepository<OtpToken, Long> {
// Find the latest unused OTP for a user of a specific type
    Optional<OtpToken> findTopByUser_IdAndTypeAndIsUsedFalseOrderByCreatedAtDesc(Long userId, OtpType type);

// Delete all OTPs for a user after successful verification (cleanup)
    void deleteAllByUser_IdAndType(Long userId, OtpType type);

}
