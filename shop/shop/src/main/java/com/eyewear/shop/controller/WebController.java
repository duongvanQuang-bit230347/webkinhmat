package com.eyewear.shop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class WebController {

    @GetMapping("/")
    public String homePage() { return "index"; }

    @GetMapping("/login")
    public String loginPage() { return "login"; }

    @GetMapping("/register")
    public String registerPage() { return "register"; }

    @GetMapping("/admin")
    public String adminPage() { return "admin"; }

    @GetMapping("/shop")
    public String shopPage() { return "shop"; }

    @GetMapping("/product/{id}")
    public String productDetail(@PathVariable Long id) { return "product-detail"; }

    @GetMapping("/cart")
    public String cartPage() { return "cart"; }

    // THÊM ĐƯỜNG DẪN NÀY
    @GetMapping("/profile")
    public String profilePage() { return "profile"; }
}