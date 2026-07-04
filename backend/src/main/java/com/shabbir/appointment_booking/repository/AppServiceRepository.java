package com.shabbir.appointment_booking.repository;

import com.shabbir.appointment_booking.entity.AppService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppServiceRepository extends JpaRepository<AppService,Long> {

    //weather the service exist or not
    boolean existsByName(String name);

    //get the list of the services that are available

    List <AppService> findAllByOrderByNameAsc();


}
