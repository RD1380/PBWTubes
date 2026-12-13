package com.example.demo.service;
import com.example.demo.AuthUser;
import com.example.demo.models.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    // Login menggunakan email & verifikasi hash password
    public AuthUser authentication(String email, String rawPassword) {
        if (email == null || email.isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("Email dan password wajib diisi!");
        }

        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (PasswordUtil.verifyPassword(rawPassword, user.getPassword())) {
                return new AuthUser(
                        user.getId(),
                        user.getEmail(),
                        user.getUsername(),
                        user.getFullname(),
                        user.getRole()
                );
            }
        }
        return null;
    }

    // Registrasi user baru (return false jika email sudah terdaftar)
    public boolean registerUserBaru(String nama, String email, String rawPassword) {
        if (userRepository.existsByEmail(email)) {
            return false;
        }

        String idUser = UUID.randomUUID().toString();
        String baseUsername = email.split("@")[0];
        String username = userRepository.existsByUsername(baseUsername)
                ? baseUsername + "_" + idUser.substring(0, 4)
                : baseUsername;

        String hashedPassword = PasswordUtil.hashPassword(rawPassword);
        User newUser = new User(idUser, email, username, nama, hashedPassword, "USER");
        userRepository.save(newUser);
        return true;
    }
}