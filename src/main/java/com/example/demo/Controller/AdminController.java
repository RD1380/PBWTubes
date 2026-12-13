package com.example.demo.Controller;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.demo.AuthUser;
import com.example.demo.models.Tag;
import com.example.demo.models.User;
import com.example.demo.service.PostService;
import com.example.demo.service.TagService;
import com.example.demo.service.UserService;
import com.example.demo.view.TagRow;
import com.example.demo.view.UserRow;

import jakarta.servlet.http.HttpSession;

@Controller
public class AdminController {
    private static final int PAGE_SIZE = 10;
    @Autowired
    private TagService tagService;
    @Autowired
    private UserService userService;
    @Autowired
    private PostService postService;

    @GetMapping("/admin/tags")
    public String tags(@RequestParam(value = "sort", defaultValue = "name_asc") String sort,
                       @RequestParam(value = "search", defaultValue = "") String search,
                       @RequestParam(value = "page", defaultValue = "1") int page,
                       Model model) {
        fillTagModel(model, sort, search, page);
        return "admin_tags";
    }

    @PostMapping("/admin/tags")
    public String createTag(@RequestParam(value = "name", defaultValue = "") String name, Model model) {
        try {
            tagService.createTag(name);
            return "redirect:/admin/tags";
        } catch (IllegalArgumentException e) {
            fillTagModel(model, "name_asc", "", 1);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("tagName", name);
            return "admin_tags";
        }
    }

    @PostMapping("/admin/tags/delete")
    public String deleteTag(@RequestParam("id") String idTag) {
        tagService.deleteTag(idTag);
        return "redirect:/admin/tags";
    }

    @GetMapping(value = "/admin/tags/stats", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String tagStats() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Map.Entry<String, Integer> e : tagService.getTagUsageStats(null).entrySet()) {
            if (e.getValue() == null || e.getValue() <= 0) continue;
            if (!first) sb.append(',');
            sb.append("{\"nama\":\"").append(escapeJson(e.getKey()))
              .append("\",\"value\":").append(e.getValue()).append('}');
            first = false;
        }
        return sb.append(']').toString();
    }

    private void fillTagModel(Model model, String sort, String search, int page) {
        Map<String, Integer> stats = tagService.getTagUsageStats(null);
        String keyword = search.trim().toLowerCase();

        List<TagRow> rows = new ArrayList<>();
        for (Tag t : tagService.getAllTagsSorted("asc")) {
            if (!keyword.isEmpty() && !t.getTagName().toLowerCase().contains(keyword)) continue;
            rows.add(new TagRow(t.getId(), t.getTagName(), stats.getOrDefault(t.getTagName(), 0)));
        }

        Comparator<TagRow> byName = Comparator.comparing(TagRow::getName, String.CASE_INSENSITIVE_ORDER);
        Comparator<TagRow> byUsed = Comparator.comparingInt(TagRow::getCount);
        switch (sort) {
            case "name_desc" -> rows.sort(byName.reversed());
            case "used_asc" -> rows.sort(byUsed);
            case "used_desc" -> rows.sort(byUsed.reversed());
            default -> { sort = "name_asc"; rows.sort(byName); }
        }

        int totalPages = (int) Math.ceil((double) rows.size() / PAGE_SIZE);
        int current = Math.min(Math.max(1, page), Math.max(1, totalPages));
        int from = Math.min((current - 1) * PAGE_SIZE, rows.size());
        int to = Math.min(from + PAGE_SIZE, rows.size());

        model.addAttribute("tags", rows.subList(from, to));
        model.addAttribute("sort", sort);
        model.addAttribute("search", search);
        model.addAttribute("page", current);
        model.addAttribute("totalPages", totalPages);
    }

    @GetMapping("/admin/users")
    public String users(@RequestParam(value = "sort", defaultValue = "username_asc") String sort,
                        @RequestParam(value = "search", defaultValue = "") String search,
                        @RequestParam(value = "page", defaultValue = "1") int page,
                        Model model) {
        String sortBy = sort.startsWith("fullname") ? "fullname" : "username";
        String direction = sort.endsWith("_desc") ? "desc" : "asc";

        List<User> all = userService.searchAndSortUsers(search, sortBy, direction);

        int totalPages = (int) Math.ceil((double) all.size() / PAGE_SIZE);
        int current = Math.min(Math.max(1, page), Math.max(1, totalPages));
        int from = Math.min((current - 1) * PAGE_SIZE, all.size());
        int to = Math.min(from + PAGE_SIZE, all.size());

        List<UserRow> rows = new ArrayList<>();
        for (User u : all.subList(from, to)) {
            int count = postService.getPostsByUser(u.getId()).size();
            rows.add(new UserRow(u.getId(), u.getUsername(), u.getFullname(), count));
        }

        model.addAttribute("users", rows);
        model.addAttribute("sort", sortBy + "_" + direction);
        model.addAttribute("search", search);
        model.addAttribute("page", current);
        model.addAttribute("totalPages", totalPages);
        return "admin_users";
    }

    @PostMapping("/admin/users/delete")
    public String deleteUser(@RequestParam("id") String idUser, HttpSession session) {
        AuthUser currentUser = (AuthUser) session.getAttribute(LoginController.SESSIONKEY);
        if (currentUser != null && !currentUser.getId().equals(idUser)) {
            userService.deleteUser(idUser);
        }
        return "redirect:/admin/users";
    }

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
