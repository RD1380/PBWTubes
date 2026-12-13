package com.example.demo.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;

@Controller
public class DashboardController {
    @GetMapping("/")
    public String homepage(HttpSession session, Model model) {
        model.addAttribute("currentUser", session.getAttribute(LoginController.SESSIONKEY));
        return "homepage";
    }

    @GetMapping({"/dashboard", "/user/dashboard"})
    public String dashboard() {return "redirect:/feeds";}
    @GetMapping("/admin/dashboard")
    public String adminDashboard() {return "redirect:/admin/users";}
    @GetMapping("/homepage.html")
    public String aliasHomepage() {return "redirect:/";}
    @GetMapping("/login.html")
    public String aliasLogin() {return "redirect:/login";}
    @GetMapping("/register.html")
    public String aliasRegister() {return "redirect:/register";}
    @GetMapping("/feeds.html")
    public String aliasFeeds() {return "redirect:/feeds";}
    @GetMapping("/detail.html")
    public String aliasDetail() {return "redirect:/feeds";}
    @GetMapping("/upload.html")
    public String aliasUpload() {return "redirect:/upload";}
    @GetMapping("/profile.html")
    public String aliasProfile() {return "redirect:/profile";}
    @GetMapping("/admin_users.html")
    public String aliasAdminUsers() {return "redirect:/admin/users";}
    @GetMapping("/admin_tags.html")
    public String aliasAdminTags() {return "redirect:/admin/tags";}
}
