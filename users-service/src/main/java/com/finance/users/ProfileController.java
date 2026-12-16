package com.finance.users;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfileController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public UserDto getProfile(@AuthenticationPrincipal AppUserDetails currentUser) {
        User user = userRepository.findById(currentUser.getId()).orElseThrow();
        return new UserDto(user.getId(), user.getLogin(), user.getDisplayName());
    }

    @PutMapping
    public UserDto updateProfile(
            @AuthenticationPrincipal AppUserDetails currentUser,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        User user = userRepository.findById(currentUser.getId()).orElseThrow();
        if (request.displayName() != null && !request.displayName().isBlank()) {
            user.setDisplayName(request.displayName());
        }
        if (request.password() != null && !request.password().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        userRepository.save(user);
        return new UserDto(user.getId(), user.getLogin(), user.getDisplayName());
    }
}
