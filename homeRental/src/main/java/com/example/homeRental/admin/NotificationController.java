package com.example.homeRental.admin;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

/** Any signed-in user can read the messages sent to them (e.g. why their listing was rejected). */
@Controller
class NotificationController {

    private final AdminService service;

    NotificationController(AdminService service) {
        this.service = service;
    }

    @GetMapping("/notifications")
    String notifications(Principal user, Model model) {
        model.addAttribute("username", user.getName());
        model.addAttribute("notifications", service.notificationsFor(user.getName()));
        return "moderation/notifications";
    }
}
