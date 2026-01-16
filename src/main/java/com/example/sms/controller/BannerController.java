package com.example.sms.controller;

import com.example.sms.model.Banner;
import com.example.sms.services.BannerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/banners")

public class BannerController {

    private final BannerService bannerService;

    public BannerController(BannerService bannerService) {
        this.bannerService = bannerService;
    }

    // --- LIST ALL BANNERS ---
    @GetMapping
    public String listBanners(Model model) {
        model.addAttribute("banners", bannerService.getAll());
        return "banners/list"; // src/main/resources/templates/banners/list.html
    }

    // --- CREATE FORM ---
    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("banner", new Banner());
        return "banners/form"; // src/main/resources/templates/banners/form.html
    }

    // --- SAVE BANNER ---
    @PostMapping("/save")
    public String saveBanner(@ModelAttribute Banner banner) {
        bannerService.save(banner);
        return "redirect:/banners";
    }

    // --- EDIT FORM ---
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Optional<Banner> optionalBanner = bannerService.getById(id);
        if (optionalBanner.isPresent()) {
            model.addAttribute("banner", optionalBanner.get());
            return "banners/form"; // dùng chung form
        } else {
            return "redirect:/banners"; // hoặc trang báo lỗi
        }
    }

    // --- DELETE BANNER ---
    @GetMapping("/delete/{id}")
    public String deleteBanner(@PathVariable Long id) {
        bannerService.delete(id);
        return "redirect:/banners";
    }
}
