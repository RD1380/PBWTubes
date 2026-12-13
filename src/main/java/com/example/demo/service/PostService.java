package com.example.demo.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.example.demo.AuthUser;
import com.example.demo.models.Post;
import com.example.demo.repository.PostRepository;

@Service
public class PostService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private FileStorageService fileStorageService;

    public Post createPost(AuthUser user, MultipartFile file, String description, List<String> tagIds) {
        if (description != null && description.length() > 120) {
            throw new IllegalArgumentException("Deskripsi maksimal 120 karakter!");
        }

        String idPost = UUID.randomUUID().toString();
        String imageUrl = fileStorageService.saveImage(file);

        Post newPost = new Post(idPost, user.getId(), imageUrl, description, LocalDate.now());
        postRepository.save(newPost);
        postRepository.savePostTags(idPost, tagIds);

        return newPost;
    }

    public Optional<Post> findById(String idPost) {
        return postRepository.findById(idPost);
    }

    public List<Post> getPostsByUser(String idUser) {
        return postRepository.findByUserId(idUser);
    }

    public List<Post> getDashboardPosts(String tagKeyword, int page, int size, String sortDir) {
        int offset = Math.max(0, page) * size;
        return postRepository.findDashboardPosts(tagKeyword, size, offset, sortDir);
    }

    public int getTotalPages(String tagKeyword, int size) {
        int totalPosts = postRepository.countDashboardPosts(tagKeyword);
        return (int) Math.ceil((double) totalPosts / size);
    }

    public void updatePost(String idPost, AuthUser currentUser, String newDescription, List<String> tagIds) {
        Post post = postRepository.findById(idPost)
                .orElseThrow(() -> new IllegalArgumentException("Postingan tidak ditemukan!"));

        if (!post.getIdUser().equals(currentUser.getId())) {
            throw new SecurityException("Tidak berhak mengedit postingan ini!");
        }
        if (newDescription != null && newDescription.length() > 120) {
            throw new IllegalArgumentException("Deskripsi maksimal 120 karakter!");
        }

        postRepository.updateDescription(idPost, newDescription);
        postRepository.replacePostTags(idPost, tagIds);
    }

    public void deletePost(String idPost, AuthUser currentUser) {
        Post post = postRepository.findById(idPost)
                .orElseThrow(() -> new IllegalArgumentException("Postingan tidak ditemukan!"));

        boolean isOwner = post.getIdUser().equals(currentUser.getId());
        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentUser.getRole());

        if (!isOwner && !isAdmin) {
            throw new SecurityException("Akses ditolak!");
        }

        fileStorageService.deleteFile(post.getImageUrl());
        postRepository.deleteById(idPost);
    }
}