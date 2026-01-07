package com.fotonhanh.controller;

import com.fotonhanh.model.PhotographerDTO;
import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.model.studio.StudioInformationDTO;
import com.fotonhanh.service.BusinessProfileService;
import com.fotonhanh.service.PhotographerService;
import com.fotonhanh.service.UserService;
import com.fotonhanh.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/business-profile")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class BusinessProfileController {

    private final PhotographerService photographerService;
    private final BusinessProfileService businessProfileService;
    private final JwtUtil jwtUtil;
    @Autowired
    private UserService userService;

    @PostMapping("/search-photographer")
    public ResultInfo<?> searchPhotographer(@RequestBody PhotographerDTO request) {
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
        log.info(String.valueOf(request));
        Page<PhotographerDTO> result = photographerService.searchPhotographers(request, pageable, "ROLE_PHOTOGRAPHER");
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Lấy thông tin thành công ")
                .data(result)
                .build();
    }

    @PostMapping("/search-studio")
    public ResultInfo<?> searchStudio(@RequestBody PhotographerDTO request) {
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
        log.info(String.valueOf(request));
        Page<PhotographerDTO> result = photographerService.searchPhotographers(request, pageable, "ROLE_STUDIO");
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Lấy thông tin thành công ")
                .data(result)
                .build();
    }

    @GetMapping("/top-10-photographers")
    public ResultInfo<?> getTop4Photographers(Pageable pageable) {
        Page<PhotographerDTO> getTop4 = photographerService.getTop10byPhotograherRating();
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Lấy thông tin thành công ")
                .data(getTop4)
                .build();
    }

    @GetMapping("/top-10-studios")
    public ResultInfo<?> getTop4Studio(Pageable pageable) {
        Page<PhotographerDTO> getTop4 = photographerService.getTop10byStudioRating();
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Lấy thông tin thành công ")
                .data(getTop4)
                .build();
    }

    @GetMapping("/{id}")
    public ResultInfo<?> getDetail(@PathVariable Long id,
                                   @RequestHeader(value = "Authorization", required = false) String token) {

        PhotographerDTO photographerDetail = photographerService.getPhotographerDetail(id, token);

        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Lấy thông tin thành công ")
                .data(photographerDetail)
                .build();
    }

    @GetMapping("/get-information-for-studio/{id}")
    public ResultInfo<?> getInformationForStudio(@PathVariable("id") Long id) {
        StudioInformationDTO dto = businessProfileService.getStudioInformationById(id);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .data(dto)
                .build();
    }

}
