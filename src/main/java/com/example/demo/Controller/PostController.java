package com.example.demo.controller;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.AuthUser;
import com.example.demo.models.Post;
import com.example.demo.models.Tag;
import com.example.demo.service.PostService;
import com.example.demo.service.TagService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/posts")
public class PostController {

    @Autowired
    private PostService postService;

    @Autowired
    private TagService tagService;

    // Daftar gambar milik sendiri
    @GetMapping("/my-posts")
    public String myPosts(HttpSession session, Model model) {
        AuthUser currentUser = (AuthUser) session.getAttribute(LoginController.SESSIONKEY);
        List<Post> myPosts = postService.getPostsByUser(currentUser.getId());

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("posts", myPosts);
        return "posts/my-posts";
    }

    // Form unggah gambar baru
    @GetMapping("/create")
    public String createPostForm(HttpSession session, Model model) {
        AuthUser currentUser = (AuthUser) session.getAttribute(LoginController.SESSIONKEY);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("allTags", tagService.getAllTagsSorted("asc"));
        return "posts/create";
    }

    // Proses unggah gambar baru
    @PostMapping("/create")
    public String createPostProcess(@RequestParam("file") MultipartFile file,
                                    @RequestParam(value = "description", defaultValue = "") String description,
                                    @RequestParam(value = "tagIds", required = false) List<String> tagIds,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        AuthUser currentUser = (AuthUser) session.getAttribute(LoginController.SESSIONKEY);
        try {
            postService.createPost(currentUser, file, description.trim(), tagIds);
            redirectAttributes.addFlashAttribute("pesanSukses", "Gambar berhasil diunggah!");
            return "redirect:/user/dashboard";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("pesanError", e.getMessage());
            return "redirect:/posts/create";
        }
    }

    // Form edit postingan milik sendiri
    @GetMapping("/edit/{id}")
    public String editPostForm(@PathVariable("id") String idPost,
                               HttpSession session,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        AuthUser currentUser = (AuthUser) session.getAttribute(LoginController.SESSIONKEY);
        Optional<Post> postOpt = postService.findById(idPost);

        if (postOpt.isEmpty() || !postOpt.get().getIdUser().equals(currentUser.getId())) {
            redirectAttributes.addFlashAttribute("pesanError", "Postingan tidak ditemukan atau akses ditolak.");
            return "redirect:/posts/my-posts";
        }

        List<String> selectedTagIds = tagService.getTagsByPostId(idPost)
                .stream()
                .map(Tag::getId)
                .collect(Collectors.toList());

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("post", postOpt.get());
        model.addAttribute("allTags", tagService.getAllTagsSorted("asc"));
        model.addAttribute("selectedTagIds", selectedTagIds);
        return "posts/edit";
    }

    // Proses simpan edit postingan milik sendiri
    @PostMapping("/edit/{id}")
    public String editPostProcess(@PathVariable("id") String idPost,
                                  @RequestParam(value = "description", defaultValue = "") String description,
                                  @RequestParam(value = "tagIds", required = false) List<String> tagIds,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        AuthUser currentUser = (AuthUser) session.getAttribute(LoginController.SESSIONKEY);
        try {
            postService.updatePost(idPost, currentUser, description.trim(), tagIds);
            redirectAttributes.addFlashAttribute("pesanSukses", "Postingan berhasil diperbarui!");
            return "redirect:/posts/my-posts";
        } catch (IllegalArgumentException | SecurityException e) {
            redirectAttributes.addFlashAttribute("pesanError", e.getMessage());
            return "redirect:/posts/edit/" + idPost;
        }
    }

    // Hapus postingan milik sendiri
    @PostMapping("/delete/{id}")
    public String deletePost(@PathVariable("id") String idPost,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        AuthUser currentUser = (AuthUser) session.getAttribute(LoginController.SESSIONKEY);
        try {
            postService.deletePost(idPost, currentUser);
            redirectAttributes.addFlashAttribute("pesanSukses", "Postingan berhasil dihapus.");
        } catch (IllegalArgumentException | SecurityException e) {
            redirectAttributes.addFlashAttribute("pesanError", e.getMessage());
        }
        return "redirect:/posts/my-posts";
    }
}