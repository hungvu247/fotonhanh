package com.fotonhanh.controller;

import com.fotonhanh.entity.BannerEntity;
import com.fotonhanh.repository.BannerRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class PublicPageController {

    private final BannerRepository bannerRepository;

    public PublicPageController(BannerRepository bannerRepository) {
        this.bannerRepository = bannerRepository;
    }

    @GetMapping("/terms")
    public String terms() {
        return "forward:/terms.html";
    }

    @GetMapping("/contact")
    public String contact() {
        return "forward:/contact.html";
    }

    @GetMapping("/api/banners")
    @ResponseBody
    public Map<String, Object> getBanners(@RequestParam String placement,
                                          @RequestParam(defaultValue = "Active") String status) {
        List<BannerEntity> banners = bannerRepository.findActiveByPlacement(placement, status, new Date());
        Map<String, Object> resp = new HashMap<>();
        resp.put("content", banners);
        return resp;
    }
}
