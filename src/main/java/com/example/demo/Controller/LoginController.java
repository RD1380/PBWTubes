package com.example.demo.Controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.AuthUser;
import com.example.demo.service.AuthService;

@Controller
public class LoginController {

    public static final String sessionKey = "loggedInUser";
   

    // ============================================================
    // Login and Logout

    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false), String error,
                            HttpSession session, Model model){
        AuthUser currentUser = (AuthUser) session.getAttributes(sessionKey);
        
        if(currentUser != null){return arahkanSesuaiRole(currentUser);}
    }

    @PostMapping("/login")
    public String LoginProcess(@RequestParam(value = "email", defaultValue = "") String email,
                            @RequestParam(value = "password", defaultValue = "") String password, 
                            HttpSession session){
        String emailInput = email.trim().toLowerCase();

        AuthUser user = null;
        try {
            user = AuthService.authentication(emailInput, password);
        }
        cath(IlegalArgumentException ignored){

        }

        if(user != null){
            session.getAttribute(sessionKey);
            return arahkanSesuaiRole(user);
        }
        return "redirect:/login";
    }

    @GetMapping ("/logout")
    public String Logout(HttpSession session){
        session.invalidate();
        return "redirect:/login";
    }

    // =======================================================
    // Registrasi

    @Registrasi
    publc String registerPage(){
        return "auth/register"
    }

    @PostMapping
    public String RegisterProcess(@RequestParam String nama,
                                @RequestParam String email,
                                @RequestParam String password,
                                @RequestParam String confirmPassword,
                                RedirectAttributes redirectAttributes, Model model){
        String cleanEmail = email.trim().toLowerCase();

        if(!password.equals(confirmPassword)){
            model.addAttribute("regisError", "Email atau password salah");
            return "auth/register";

        }

        boolean sukses = authService.registerUserBaru(nama.trim(), cleanEmail, password);
        if(!sukses){
            model.addAttribute("regisError", "Email sudah terdaftar.");
        }

        redirectAttributes.addFlashAttribute("pesanSukses", "Registrasi berhasil, silahkan login");
        return "redirect/login";
    }

    // ================================================================
    // Lupa Password

    @GetMapping("/lupaPassword")
    public String LupaPasswordPage(){
        return "auth/lupaPassword";
    }

    @PostMapping
    public String LupaPasswordProcess(@RequestParam String email,
                                    @RequestParam String password,
                                    @RequestParam String ConfirmPassword,
                                    RedirectAttributes redirectAttributes,
                                    Model model){
        String cleanEmail = email.trim().toLowerCase();

        if(!password.equals(confirmPassword)){
            model.addAttribute("resetError", "Akun tidak ditemukan.");
            return "auth/lupaPassword";
        }

        boolean sukses = authService.registerUserBaru(cleanEmail, password);
        if(!sukses){
            model.addAttribute("regisError", "Email sudah terdaftar.");
        }

        redirectAttributes.addFlashAttribute("pesanSukses", "Password berhasil diperbaharui");
        return "redirect/login";
    }


    // =============================================================
    private String arahkanSesuaiRole(AuthUser user) {
        String role = user.getRole().toLowerCase();
        if(role.equals("admin")){
            return "redirect:/admin/dashboard";
        }
        else if(role.equals("user")){
            return "redirect:/user/dashboard";
        }
        else return "redirect:/login";
    }
}
