package com.example.sms.mapper;

import com.example.sms.dto.BannerDTO;
import com.example.sms.model.Banner;

public class BannerMapper {

    public static BannerDTO toDTO(Banner banner) {
        return new BannerDTO(
                banner.getId(),
                banner.getTitle(),
                banner.getImageUrl(),
                banner.getLink(),
                banner.getStatus()
        );
    }

    public static Banner toEntity(BannerDTO dto) {
        Banner banner = new Banner();
        banner.setId(dto.getId());
        banner.setTitle(dto.getTitle());
        banner.setImageUrl(dto.getImageUrl());
        banner.setLink(dto.getLink());
        banner.setStatus(dto.isStatus());
        return banner;
    }
}
