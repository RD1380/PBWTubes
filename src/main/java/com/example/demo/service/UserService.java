package com.example.demo.service;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.models.Post;
import com.example.demo.models.User;
import com.example.demo.repository.PostRepository;
import com.example.demo.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private FileStorageService fileStorageService;

    public Optional<User> findById(String idUser) {
        return userRepository.findById(idUser);
    }

    // ===========================================================================================================
    // Admin: Search & Sort user (A-Z / Z-A)
    public List<User> searchAndSortUsers(String keyword, String sortBy, String direction) {
        return userRepository.searchAndSort(keyword, sortBy, direction);
    }

    // ================================================================================================================
    // Admin: Hapus akun user beserta seluruh post & file fisiknya
    public void deleteUser(String idUser) {
        List<Post> userPosts = postRepository.findByUserId(idUser);
        for (Post post : userPosts) {
            fileStorageService.deleteFile(post.getImageUrl());
            postRepository.deleteById(post.getId());
        }
        userRepository.deleteById(idUser);
    }
}