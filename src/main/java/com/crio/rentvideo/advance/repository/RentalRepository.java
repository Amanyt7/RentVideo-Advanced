package com.crio.rentvideo.advance.repository;

import com.crio.rentvideo.advance.model.Rental;
import com.crio.rentvideo.advance.model.User;
import com.crio.rentvideo.advance.model.Video;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {
    int countByUserAndIsActiveTrue(User user);
    Optional<Rental> findByUserAndVideoAndIsActiveTrue(User user, Video video);
}