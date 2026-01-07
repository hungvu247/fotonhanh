package com.fotonhanh.controller;

import com.fotonhanh.constant.BusinessLocationMessageEnum;
import com.fotonhanh.entity.BusinessLocationEntity;
import com.fotonhanh.model.BusinessLocationDTO;
import com.fotonhanh.model.BusinessLocationResponse;
import com.fotonhanh.model.ResultInfo;
import com.fotonhanh.service.BusinessLocationService;
import com.fotonhanh.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/business-location")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class BusinessLocationController {
    private final BusinessLocationService locationService;
    private final JwtUtil jwtUtil;

    @PostMapping
    public ResultInfo<?> createLocation(@RequestBody BusinessLocationDTO request,
                                        @RequestHeader("Authorization") String token) {
        try {
            String username = jwtUtil.getUsernameFromToken(token);
            BusinessLocationDTO newLocation = locationService.createLocation(request, username);

            return ResultInfo.builder()
                    .status(ResultInfo.RESULT_OK)
                    .message(BusinessLocationMessageEnum.CREATE_SUCCESSFULLY.getMessage())
                    .data(newLocation)
                    .build();
        } catch (Exception e) {
            return ResultInfo.builder().status((long) HttpStatus.MULTI_STATUS.value()).message(e.getMessage()).build();
        }
    }

    @GetMapping("/{id}")
    public ResultInfo<?> getLocationById(@PathVariable Long id) {
        BusinessLocationEntity location = locationService.getLocationById(id);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Lấy thông tin thành công ")
                .data(location)
                .build();

    }

    @GetMapping("/user/{userId}")
    public ResultInfo<?> getLocationsForBusinessProfile(@PathVariable Long userId) {
        List<BusinessLocationResponse> locations = locationService.getLocationByUser(userId);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Lấy thông tin thành công ")
                .data(locations)
                .build();

    }

    // ------------------- 3. READ ALL BY CURRENT USER (/me) -------------------
    @GetMapping("/me")
    public ResultInfo<?> getLocationsForCurrentUser(@RequestHeader("Authorization") String token) {

        String username = jwtUtil.getUsernameFromToken(token);
        List<BusinessLocationEntity> locations = locationService.getLocationsByUsername(username);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Lấy thông tin thành công ")
                .data(locations)
                .build();

    }

    @PutMapping("/{id}")
    public ResultInfo<?> updateLocation(@PathVariable Long id,
                                        @RequestBody BusinessLocationDTO locationDTO,
                                        @RequestHeader("Authorization") String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        BusinessLocationEntity updatedLocation = locationService.updateLocation(id, locationDTO, username);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Lấy thông tin thành công ")
                .data(updatedLocation)
                .build();
    }

    @DeleteMapping("/{id}")
    public ResultInfo<Object> deleteLocation(@PathVariable Long id,
                                             @RequestHeader("Authorization") String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        locationService.deleteLocation(id, username);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Lấy thông tin thành công ").data(null)
                .build();
    }

    @PutMapping("/{id}/set-primary")
    public ResultInfo<?> setPrimaryLocation(@PathVariable Long id,
                                            @RequestHeader("Authorization") String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        BusinessLocationEntity location = locationService.setPrimaryLocation(id, username);
        return ResultInfo.builder()
                .status(ResultInfo.RESULT_OK)
                .message("Lấy thông tin thành công ")
                .data(location)
                .build();
    }
}