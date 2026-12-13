package com.example.demo.controller;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.AuthUser;
import com.example.demo.models.Post;
import com.example.demo.models.Tag;
import com.example.demo.service.PostService;
import com.example.demo.service.TagService;

import jakarta.servlet.http.HttpSession;

@Controller
public class DashboardController {

    @Autowired
    private PostService postService;

    @Autowired
    private TagService tagService;

    // Halaman publik untuk Mode Guest (juga bisa diakses User)
    @GetMapping({"/", "/dashboard"})
    public String guestDashboard(@RequestParam(value = "tag", required = false) String tagKeyword,
                                 @RequestParam(value = "sort", defaultValue = "desc") String sortDir,
                                 @RequestParam(value = "page", defaultValue = "0") int page,
                                 @RequestParam(value = "size", defaultValue = "9") int size,
                                 HttpSession session,
                                 Model model) {
        return renderDashboard(tagKeyword, sortDir, page, size, session, model);
    }

    // Halaman Dashboard khusus User setelah login (diproteksi AuthInterceptor)
    @GetMapping("/user/dashboard")
    public String userDashboard(@RequestParam(value = "tag", required = false) String tagKeyword,
                                @RequestParam(value = "sort", defaultValue = "desc") String sortDir,
                                @RequestParam(value = "page", defaultValue = "0") int page,
                                @RequestParam(value = "size", defaultValue = "9") int size,
                                HttpSession session,
                                Model model) {
        return renderDashboard(tagKeyword, sortDir, page, size, session, model);
    }

    private String renderDashboard(String tagKeyword, String sortDir, int page, int size,
                                   HttpSession session, Model model) {
        AuthUser currentUser = (AuthUser) session.getAttribute(LoginController.SESSIONKEY); // null jika Mode Guest

        List<Post> posts = postService.getDashboardPosts(tagKeyword, page, size, sortDir);
        int totalPages = postService.getTotalPages(tagKeyword, size);
        List<Tag> allTags = tagService.getAllTagsSorted("asc");
        Map<String, Integer> topTags = tagService.getTagUsageStats(10); // List 10 tag terbesar

        model.addAttribute("currentUser", currentUser); // null jika Mode Guest
        model.addAttribute("posts", posts);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("tagKeyword", tagKeyword != null ? tagKeyword : "");
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("allTags", allTags);
        model.addAttribute("topTags", topTags);

        return "dashboard/index";
    }
}