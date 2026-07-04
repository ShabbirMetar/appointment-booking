package com.shabbir.appointment_booking.repository;

import com.shabbir.appointment_booking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository //declaring the interface as repository so that during component scan it gets scan and the bean is to be created
public interface UserRepository extends JpaRepository<User, Long> {

//methods to find the user(Student or Admin)
    Optional<User> findByEmail(String email);
    Optional<User> findByEnrollmentNumber(String enrollmentNumber);
//    Optional<User> findByPhoneNumber(String phoneNumber);

//methods to see weather the User(Student or Admin) exist or not
    boolean existsByEmail(String email);
    boolean existsByEnrollmentNumber(String enrollmentNumber);
    boolean existsByPhoneNumber(String phoneNumber);

}
