package com.fotonhanh.model.studio;

import com.fotonhanh.model.LocationDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudioInformationDTO {
    private String studioName;
    private Long numberOfBooking;
    private Long numberOfReviews;
    private String imgCoverUrl;
    private String imgAvtUrl;
    private List<LocationDTO> locations = new ArrayList<>();
    private String phoneNumber;
    private String email;
    private String linkFacebook;
    private String linkInstagram;
    private String linkWebsite;
    private String linkTiktok;
    private Double rating;
    private boolean isVerified;

    public StudioInformationDTO(String studioName, Long numberOfBooking, Long numberOfReviews, String imgCoverUrl, String imgAvtUrl, String phoneNumber, String email, String linkFacebook, String linkInstagram, String linkWebsite, String linkTiktok, Double rating, boolean isVerified) {
        this.studioName = studioName;
        this.numberOfBooking = numberOfBooking;
        this.numberOfReviews = numberOfReviews;
        this.imgCoverUrl = imgCoverUrl;
        this.imgAvtUrl = imgAvtUrl;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.linkFacebook = linkFacebook;
        this.linkInstagram = linkInstagram;
        this.linkWebsite = linkWebsite;
        this.linkTiktok = linkTiktok;
        this.rating = rating;
        this.isVerified = isVerified;
    }
}
