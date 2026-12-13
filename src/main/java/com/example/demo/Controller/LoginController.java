package com.example.demo.controller;
import com.example.demo.AuthUser;
import com.example.demo.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LoginController {

    public static final String SESSIONKEY = "loggedInUser";

    @Autowired
    private AuthService authService;

    // ============================================================
    // Login and Logout

    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                            HttpSession session, Model model) {
        AuthUser currentUser = (AuthUser) session.getAttribute(SESSIONKEY);

        if (currentUser != null) {
            return arahkanSesuaiRole(currentUser);
        }
        if (error != null) {
            model.addAttribute("loginError", "Email atau password salah.");
        }
        return "auth/login";
    }

    @PostMapping("/login")
    public String loginProcess(@RequestParam(value = "email", defaultValue = "") String email,
                               @RequestParam(value = "password", defaultValue = "") String password,
                               HttpSession session) {
        String emailInput = email.trim().toLowerCase();

        AuthUser user = null;
        try {
            user = authService.authentication(emailInput, password);
        } catch (IllegalArgumentException ignored) {
        }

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

    // =======================================================
    // Registrasi

    @GetMapping("/register")
    public String registerPage() {
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerProcess(@RequestParam String nama,
                                  @RequestParam String email,
                                  @RequestParam String password,
                                  @RequestParam String confirmPassword,
                                  RedirectAttributes redirectAttributes,
                                  Model model) {
        String cleanEmail = email.trim().toLowerCase();

        if (!password.equals(confirmPassword)) {
            model.addAttribute("regisError", "Konfirmasi password tidak cocok.");
            return "auth/register";
        }

        boolean sukses = authService.registerUserBaru(nama.trim(), cleanEmail, password);
        if (!sukses) {
            model.addAttribute("regisError", "Email sudah terdaftar.");
            return "auth/register";
        }

        redirectAttributes.addFlashAttribute("pesanSukses", "Registrasi berhasil, silakan login.");
        return "redirect:/login";
    }

    // =============================================================
    private String arahkanSesuaiRole(AuthUser user) {
        String role = user.getRole().toLowerCase();
        return switch (role) {
            case "admin" -> "redirect:/admin/dashboard";
            case "user" -> "redirect:/user/dashboard";
            default -> "redirect:/login";
        };
    }
}