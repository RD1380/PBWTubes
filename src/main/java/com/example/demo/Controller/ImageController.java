package com.example.demo.Controller;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.AuthUser;
import com.example.demo.models.Post;
import com.example.demo.service.PostService;
import com.example.demo.service.TagService;
import com.example.demo.service.UserService;
import com.example.demo.view.ImageView;
import com.example.demo.view.TagView;

import jakarta.servlet.http.HttpSession;

@Controller
public class ImageController {
    private static final int PAGE_SIZE = 12;
    @Autowired
    private PostService postService;
    @Autowired
    private TagService tagService;
    @Autowired
    private UserService userService;

    @GetMapping("/feeds")
    public String feeds(@RequestParam(value = "search", defaultValue = "") String search,
                        @RequestParam(value = "page", defaultValue = "1") int page,
                        HttpSession session, Model model) {
        int current = Math.max(1, page);
        List<Post> posts = postService.getDashboardPosts(search, current - 1, PAGE_SIZE, "desc");
        int totalPages = postService.getTotalPages(search, PAGE_SIZE);
        model.addAttribute("images", toViews(posts));
        model.addAttribute("search", search);
        model.addAttribute("page", current);
        model.addAttribute("totalPages", totalPages);
        return "feeds";
    }

    @GetMapping("/images/{id}")
    public String detail(@PathVariable("id") String id, Model model) {
        Optional<Post> opt = postService.findById(id);
        if (opt.isEmpty()) {
            return "redirect:/feeds";
        }
        Post post = opt.get();
        String author = userService.findById(post.getIdUser()).map(u -> u.getFullname()).orElse("Pengguna");
        List<TagView> tags = new ArrayList<>();
        tagService.getTagsByPostId(id).forEach(t -> tags.add(new TagView(t.getId(), t.getTagName())));
        String date = post.getCreatedDate() == null ? "" : post.getCreatedDate().format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("id-ID")));
        model.addAttribute("image", new ImageView(post.getId(), post.getImageUrl(), post.getDescription(), post.getDescription(), author, date, tags));
        model.addAttribute("search", "");
        return "detail";
    }

    @GetMapping("/profile")
    public String profile(@RequestParam(value = "tab", defaultValue = "uploaded") String tab,
                          @RequestParam(value = "page", defaultValue = "1") int page,
                          HttpSession session, Model model) {
        AuthUser user = (AuthUser) session.getAttribute(LoginController.SESSIONKEY);
        if (user == null) {
            return "redirect:/login";
        }
        List<Post> mine = postService.getPostsByUser(user.getId());
        boolean uploaded = !"saved".equals(tab);
        List<Post> source = uploaded ? mine : new ArrayList<>();
        int totalPages = (int) Math.ceil((double) source.size() / PAGE_SIZE);
        int current = Math.min(Math.max(1, page), Math.max(1, totalPages));
        int from = Math.min((current - 1) * PAGE_SIZE, source.size());
        int to = Math.min(from + PAGE_SIZE, source.size());

        model.addAttribute("user", user);
        model.addAttribute("uploadedCount", mine.size());
        model.addAttribute("savedCount", 0);
        model.addAttribute("tab", uploaded ? "uploaded" : "saved");
        model.addAttribute("images", toViews(source.subList(from, to)));
        model.addAttribute("page", current);
        model.addAttribute("totalPages", totalPages);
        return "profile";
    }

    @GetMapping("/upload")
    public String uploadPage(Model model) {
        List<TagView> tags = new ArrayList<>();
        tagService.getAllTagsSorted("asc").forEach(t -> tags.add(new TagView(t.getId(), t.getTagName())));
        model.addAttribute("tags", tags);
        model.addAttribute("caption", "");
        return "upload";
    }

    @PostMapping(value = "/upload", produces = "text/plain;charset=UTF-8")
    @ResponseBody
    public ResponseEntity<String> upload(@RequestParam("file") MultipartFile file,
                                         @RequestParam(value = "caption", defaultValue = "") String caption,
                                         @RequestParam(value = "tags", required = false) List<String> tags,
                                         HttpSession session) {
        AuthUser user = (AuthUser) session.getAttribute(LoginController.SESSIONKEY);
        if (user == null) {
            return ResponseEntity.status(401).body("Silakan login terlebih dahulu.");
        }
        if (caption.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Deskripsi tidak boleh kosong.");
        }
        if (tags == null || tags.isEmpty()) {
            return ResponseEntity.badRequest().body("Pilih minimal satu tag.");
        }
        try {
            postService.createPost(user, file, caption.trim(), tags);
            return ResponseEntity.ok("OK");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    private List<ImageView> toViews(List<Post> posts) {
        List<ImageView> views = new ArrayList<>();
        for (Post p : posts) {
            views.add(new ImageView(p.getId(), p.getImageUrl(), p.getDescription(), p.getDescription(), "", "", new ArrayList<>()));
        }
        return views;
    }
}