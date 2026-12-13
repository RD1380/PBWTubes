package com.example.demo.controller;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.AuthUser;
import com.example.demo.models.Post;
import com.example.demo.models.Tag;
import com.example.demo.models.User;
import com.example.demo.service.PostService;
import com.example.demo.service.TagService;
import com.example.demo.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private TagService tagService;

    @Autowired
    private UserService userService;

    @Autowired
    private PostService postService;

    // Dashboard Admin: Grafik penggunaan tag & moderasi postingan
    @GetMapping("/dashboard")
    public String adminDashboard(@RequestParam(value = "page", defaultValue = "0") int page,
                                 HttpSession session,
                                 Model model) {
        AuthUser currentUser = (AuthUser) session.getAttribute(LoginController.SESSIONKEY);
        Map<String, Integer> tagStats = tagService.getTagUsageStats(null); // Semua tag untuk grafik
        List<Post> posts = postService.getDashboardPosts(null, page, 12, "desc");
        int totalPages = postService.getTotalPages(null, 12);

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("tagStats", tagStats);
        model.addAttribute("posts", posts);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        return "admin/dashboard";
    }

    // ==================== MANAJEMEN TAG ====================

    @GetMapping("/tags")
    public String manageTags(@RequestParam(value = "sort", defaultValue = "asc") String sortDir,
                             HttpSession session,
                             Model model) {
        AuthUser currentUser = (AuthUser) session.getAttribute(LoginController.SESSIONKEY);
        List<Tag> tags = tagService.getAllTagsSorted(sortDir);
        Map<String, Integer> tagStats = tagService.getTagUsageStats(null);

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("tags", tags);
        model.addAttribute("tagStats", tagStats);
        model.addAttribute("sortDir", sortDir);
        return "admin/tags";
    }

    @PostMapping("/tags/create")
    public String createTag(@RequestParam("tagName") String tagName,
                            RedirectAttributes redirectAttributes) {
        try {
            tagService.createTag(tagName);
            redirectAttributes.addFlashAttribute("pesanSukses", "Tag berhasil ditambahkan!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("pesanError", e.getMessage());
        }
        return "redirect:/admin/tags";
    }

    @PostMapping("/tags/delete/{id}")
    public String deleteTag(@PathVariable("id") String idTag,
                            RedirectAttributes redirectAttributes) {
        tagService.deleteTag(idTag);
        redirectAttributes.addFlashAttribute("pesanSukses", "Tag berhasil dihapus dari sistem dan postingan terkait.");
        return "redirect:/admin/tags";
    }

    // ==================== MANAJEMEN USER & POSTINGAN ====================

    @GetMapping("/users")
    public String manageUsers(@RequestParam(value = "keyword", required = false) String keyword,
                              @RequestParam(value = "sortBy", defaultValue = "username") String sortBy,
                              @RequestParam(value = "direction", defaultValue = "asc") String direction,
                              HttpSession session,
                              Model model) {
        AuthUser currentUser = (AuthUser) session.getAttribute(LoginController.SESSIONKEY);
        List<User> users = userService.searchAndSortUsers(keyword, sortBy, direction);

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("users", users);
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);
        return "admin/users";
    }

    // Admin menghapus akun user beserta seluruh foto yang pernah diunggah
    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable("id") String idUser,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        AuthUser currentUser = (AuthUser) session.getAttribute(LoginController.SESSIONKEY);
        if (currentUser.getId().equals(idUser)) {
            redirectAttributes.addFlashAttribute("pesanError", "Tidak dapat menghapus akun admin yang sedang digunakan.");
            return "redirect:/admin/users";
        }

        userService.deleteUser(idUser);
        redirectAttributes.addFlashAttribute("pesanSukses", "Akun user beserta seluruh fotonya berhasil dihapus.");
        return "redirect:/admin/users";
    }

    // Admin menghapus gambar milik user
    @PostMapping("/posts/delete/{id}")
    public String deleteUserPost(@PathVariable("id") String idPost,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        AuthUser currentUser = (AuthUser) session.getAttribute(LoginController.SESSIONKEY);
        try {
            postService.deletePost(idPost, currentUser);
            redirectAttributes.addFlashAttribute("pesanSukses", "Gambar milik user berhasil dihapus.");
        } catch (IllegalArgumentException | SecurityException e) {
            redirectAttributes.addFlashAttribute("pesanError", e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }
}