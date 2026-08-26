package com.crio.rentvideo.advance.controller;

import com.crio.rentvideo.advance.model.Rental;
import com.crio.rentvideo.advance.model.User;
import com.crio.rentvideo.advance.model.Video;
import com.crio.rentvideo.advance.repository.RentalRepository;
import com.crio.rentvideo.advance.repository.UserRepository;
import com.crio.rentvideo.advance.repository.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RentalController {

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RentalRepository rentalRepository;

    @PostMapping(value = {"/videos/{videoId}/rent", "/books/{videoId}/rent"})
    public ResponseEntity<String> rentVideo(@PathVariable Long videoId, Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (rentalRepository.countByUserAndIsActiveTrue(user) >= 2) {
            return ResponseEntity.badRequest().body("Maximum active rental limit of 2 reached.");
        }

        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new RuntimeException("Video not found with id: " + videoId));

        if (!video.isAvailable()) {
            return ResponseEntity.badRequest().body("Video is currently not available.");
        }

        video.setAvailable(false);
        videoRepository.save(video);

        Rental rental = new Rental();
        rental.setUser(user);
        rental.setVideo(video);
        rental.setActive(true);
        rentalRepository.save(rental);

        return ResponseEntity.ok("Video rented successfully.");
    }

    @PostMapping(value = {"/videos/{videoId}/return", "/books/{videoId}/return"})
    public ResponseEntity<String> returnVideo(@PathVariable Long videoId, Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new RuntimeException("Video not found with id: " + videoId));

        Rental rental = rentalRepository.findByUserAndVideoAndIsActiveTrue(user, video)
                .orElseThrow(() -> new RuntimeException("No active rental found for this video and user."));

        rental.setActive(false);
        rentalRepository.save(rental);

        video.setAvailable(true);
        videoRepository.save(video);

        return ResponseEntity.ok("Video returned successfully.");
    }
}