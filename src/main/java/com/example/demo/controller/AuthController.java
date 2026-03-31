package com.example.demo.controller;

import com.example.demo.entity.AppUser;
import com.example.demo.entity.LoginHistory;
import com.example.demo.repository.AppUserRepository;
import com.example.demo.repository.LoginHistoryRepository;
import com.example.demo.security.JwtService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final AppUserRepository userRepository;
    private final LoginHistoryRepository loginHistoryRepository;

    public AuthController(AuthenticationManager authenticationManager,
                          UserDetailsService userDetailsService,
                          JwtService jwtService,
                          AppUserRepository userRepository,
                          LoginHistoryRepository loginHistoryRepository) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.loginHistoryRepository = loginHistoryRepository;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                            @RequestParam(value = "logout", required = false) String logout,
                            Model model) {
        if (error != null) {
            model.addAttribute("error", "Invalid username and password.");
        }
        if (logout != null) {
            model.addAttribute("message", "You have been logged out successfully.");
        }
        return "login";
    }

    @PostMapping("/login")
    public String loginSubmit(@RequestParam("username") String username,
                              @RequestParam("password") String password,
                              HttpServletRequest request,
                              HttpServletResponse response) {
        Optional<AppUser> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return "redirect:/login?error=true";
        }
        
        AppUser appUser = userOpt.get();
        String ipAddress = request.getRemoteAddr();

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );
            
            // Login Success
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            String jwtToken = jwtService.generateToken(userDetails);

            Cookie jwtCookie = new Cookie("JWT-TOKEN", jwtToken);
            jwtCookie.setHttpOnly(true);
            jwtCookie.setSecure(true); // Should be true in production with HTTPS
            jwtCookie.setPath("/");
            jwtCookie.setMaxAge((int) (86400000 / 1000)); // 1 day
            response.addCookie(jwtCookie);

            loginHistoryRepository.save(new LoginHistory(appUser, ipAddress, true));
            return "redirect:/home";
        } catch (AuthenticationException e) {
            // Login Failed
            loginHistoryRepository.save(new LoginHistory(appUser, ipAddress, false));
            return "redirect:/login?error=true";
        }
    }

    @GetMapping({"/", "/home"})
    public String home(Model model, HttpServletRequest request) {
        // Pass username to model if available
        if (request.getUserPrincipal() != null) {
            model.addAttribute("username", request.getUserPrincipal().getName());
        }
        return "home";
    }
}
