package com.example.demo.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.demo.AuthUser;
import com.example.demo.models.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.util.PasswordUtil;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    //============================================================================================================
    // Login
    public AuthUser authentication(String identifier, String rawPassword) {
        if (identifier == null || identifier.isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("Email/username dan password wajib diisi!");
        }

        String id = identifier.trim();
        Optional<User> userOpt = id.contains("@")
                ? userRepository.findByEmail(id.toLowerCase())
                : userRepository.findByUsername(id);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (PasswordUtil.verifyPassword(rawPassword, user.getPassword())) {
                return new AuthUser(
                        user.getId(),
                        user.getEmail(),
                        user.getUsername(),
                        user.getFullname(),
                        user.getRole());
            }
        }
        return null;
    }

    // ====================================================================================================
    // Registrasi 

    public String registerUser(String fullname, String email, String username, String rawPassword) {
        if (fullname == null || fullname.isEmpty() || email == null || email.isEmpty()
                || username == null || username.isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            return "Semua field wajib diisi!";
        }
        if (userRepository.existsByEmail(email)) {
            return "Email sudah terdaftar.";
        }
        if (userRepository.existsByUsername(username)) {
            return "Username sudah dipakai.";
        }

        String idUser = UUID.randomUUID().toString();
        String hashedPassword = PasswordUtil.hashPassword(rawPassword);
        userRepository.save(new User(idUser, email, username, fullname, hashedPassword, "user"));
        return null;
    }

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