package com.example.demo.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.AuthUser;
import com.example.demo.service.AuthService;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {
    public static final String SESSIONKEY = "loggedInUser";
    @Autowired
    private AuthService authService;

    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error, HttpSession session, Model model) {
        AuthUser currentUser = (AuthUser) session.getAttribute(SESSIONKEY);
        if (currentUser != null) {
            return arahkanSesuaiRole(currentUser);
        }
        if (error != null) {
            model.addAttribute("error", "Email/username atau password salah.");
        }
        return "login";
    }

    @PostMapping("/login")
    public String loginProcess(@RequestParam(value = "username", defaultValue = "") String username,
                               @RequestParam(value = "password", defaultValue = "") String password, HttpSession session) {
        AuthUser user = null;
        try {
            user = authService.authentication(username.trim(), password);
        } catch (IllegalArgumentException ignored) {}

        if (user != null) {
            session.setAttribute(SESSIONKEY, user);
            return arahkanSesuaiRole(user);
        }
        return "redirect:/login?error=true";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String registerProcess(@RequestParam(value = "email", defaultValue = "") String email,
                                  @RequestParam(value = "fullname", defaultValue = "") String fullname,
                                  @RequestParam(value = "username", defaultValue = "") String username,
                                  @RequestParam(value = "password", defaultValue = "") String password, Model model) {
        String error = authService.registerUser(fullname.trim(), email.trim().toLowerCase(), username.trim(), password);
        if (error != null) {
            model.addAttribute("error", error);
            return "register";
        }
        return "redirect:/login";
    }

    private String arahkanSesuaiRole(AuthUser user) {
        if ("admin".equalsIgnoreCase(user.getRole())) {
            return "redirect:/admin/users";
        }
        return "redirect:/feeds";
    }
}
