package com.example.myProject.controllers;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class SecurityController {
    
    @ModelAttribute
    public void addSecurityAttributes(
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {
        
        boolean isAuthenticated = userDetails != null;
        model.addAttribute("isAuthenticated", isAuthenticated);
        
        if (isAuthenticated) {
            model.addAttribute("username", userDetails.getUsername());
            
            boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
            boolean isModerator = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_MODERATOR"));
            
            if (isAdmin) {
                model.addAttribute("userRole", "ADMIN");
            } else if (isModerator) {
                model.addAttribute("userRole", "MODERATOR");
            } else {
                model.addAttribute("userRole", "USER");
            }
        }
    }
}