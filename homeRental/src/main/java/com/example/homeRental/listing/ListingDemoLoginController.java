package com.example.homeRental.listing;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@Profile("listing-demo")
class ListingDemoLoginController {

    @GetMapping(ListingSecurity.DEMO_LOGIN_URL)
    String login() {
        return "listing/login";
    }
}
