package com.fotonhanh.service.serviceImpl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fotonhanh.constant.ApplicationStatus;
import com.fotonhanh.constant.RoleType;
import com.fotonhanh.entity.ApplicationFileEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.entity.VerificationApplicationEntity;
import com.fotonhanh.model.ApplicationFileDTO;
import com.fotonhanh.model.ApplicationRequestDTO;
import com.fotonhanh.model.ApplicationSummaryDTO;
import com.fotonhanh.model.SearchVerificationApplicationDto;
import com.fotonhanh.model.common.BusinessException;
import com.fotonhanh.model.common.ConflictException;
import com.fotonhanh.model.studio.BranchAddressDTO;
import com.fotonhanh.model.studio.DuplicateCheckDTO;
import com.fotonhanh.model.studio.StudioRegistrationRequest;
import com.fotonhanh.repository.BusinessLocationRepository;
import com.fotonhanh.repository.BusinessProfileRepository;
import com.fotonhanh.repository.UserRepository;
import com.fotonhanh.repository.VerificationApplicationRepository;
import com.fotonhanh.service.ApplicationService;
import com.fotonhanh.service.BusinessProfileDocumentService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.sql.Date;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

    private final VerificationApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final BusinessProfileRepository businessProfileRepository;
    private final BusinessLocationRepository businessLocationRepository;
    private final BusinessProfileDocumentService businessProfileDocumentService;

    public void submitApplication(ApplicationRequestDTO dto, String principalName) {
        // Tìm user hiện tại
        UserEntity currentUser = userRepository.findByUsername(principalName)
                .or(() -> userRepository.findByEmail(principalName))
                .orElseThrow(() -> new BusinessException("User không tồn tại"));

        List<UserEntity> existingUsers = userRepository.findByPhone(dto.getPhoneNumber());

        for (UserEntity user : existingUsers) {
            if (!user.getId().equals(currentUser.getId())) {
                throw new ConflictException("Số điện thoại đã được sử dụng (nghiêm cấm trùng).");
            }
        }

        // Kiểm tra đã có đơn trước đó
        var existingOpt = applicationRepository.findByUserId(currentUser.getId());
        if (existingOpt.isPresent()) {
            VerificationApplicationEntity existing = existingOpt.get();
            if (existing.getStatus() == ApplicationStatus.PENDING.getValue() || existing.getStatus() == ApplicationStatus.APPROVED.getValue()) {
                throw new ConflictException("Bạn đã có đơn đang chờ/đã được duyệt");
            }
            // Cho phép nộp lại khi bị từ chối
            existing.setFullName(dto.getFullName());
            existing.setPhoneNumber(dto.getPhoneNumber());
            existing.setPortfolioUrl(dto.getPortfolioUrl());
            existing.setBio(dto.getBio());
            existing.setProvince(dto.getProvince());
            existing.setDistrict(dto.getDistrict());
            existing.setWard(dto.getWard());
            existing.setAddress(dto.getAddress());
            existing.setStatus(ApplicationStatus.PENDING.getValue());
            existing.setReviewedAt(null);
            existing.setReviewedBy(null);
            existing.setRejectionReason(null);
            applicationRepository.save(existing);
            return;
        }

        // Tạo đơn mới
        VerificationApplicationEntity application = VerificationApplicationEntity.builder()
                .user(currentUser)
                .applicationType(RoleType.ROLE_PHOTOGRAPHER)
                .fullName(dto.getFullName())
                .phoneNumber(dto.getPhoneNumber())
                .portfolioUrl(dto.getPortfolioUrl())
                .bio(dto.getBio())
                .province(dto.getProvince())
                .district(dto.getDistrict())
                .ward(dto.getWard())
                .address(dto.getAddress())
                .status(ApplicationStatus.PENDING.getValue())
                .build();

        applicationRepository.save(application);
    }


    @Override
    public List<ApplicationSummaryDTO> searchMyApplications(SearchVerificationApplicationDto filter, String principalName) {
        UserEntity currentUser = userRepository.findByUsername(principalName)
                .or(() -> userRepository.findByEmail(principalName))
                .orElseThrow(() -> new BusinessException("User không tồn tại"));

        ApplicationStatus status = filter != null ? filter.getStatus() : null;
        LocalDateTime start = null;
        LocalDateTime end = null;
        if (filter != null) {
            if (filter.getFromDate() != null) {
                LocalDate d = new Date(filter.getFromDate().getTime()).toLocalDate();
                start = d.atStartOfDay();
            }
            if (filter.getToDate() != null) {
                LocalDate d2 = new Date(filter.getToDate().getTime()).toLocalDate();
                end = d2.atTime(LocalTime.MAX);
            }
        }

        List<VerificationApplicationEntity> apps;
        if (status != null && start != null && end != null) {
            apps = applicationRepository.findAllByUserIdAndStatusAndCreatedAtBetween(currentUser.getId(), status, start, end);
        } else if (status != null && start == null && end == null) {
            apps = applicationRepository.findAllByUserIdAndStatus(currentUser.getId(), status);
        } else if (status == null && start != null && end != null) {
            apps = applicationRepository.findAllByUserIdAndCreatedAtBetween(currentUser.getId(), start, end);
        } else {
            apps = applicationRepository.findAllByUserId(currentUser.getId());
        }

        return apps.stream().map(this::toSummary).collect(Collectors.toList());
    }

    private ApplicationSummaryDTO toSummary(VerificationApplicationEntity app) {
        ApplicationSummaryDTO dto = new ApplicationSummaryDTO();
        dto.setId(app.getId());
        dto.setFullName(app.getFullName());
        dto.setUserEmail(app.getUser().getEmail());
        dto.setPhoneNumber(app.getPhoneNumber());
        dto.setPortfolioUrl(app.getPortfolioUrl());
        dto.setBio(app.getBio());
        dto.setProvince(app.getProvince());
        dto.setDistrict(app.getDistrict());
        dto.setWard(app.getWard());
        dto.setAddress(app.getAddress());
        dto.setCreatedAt(app.getCreatedAt());
        dto.setStatus(ApplicationStatus.fromValue(app.getStatus()).name());
        dto.setReason(app.getRejectionReason());

        // ✅ map files
        dto.setFiles(app.getFiles().stream().map(f -> new ApplicationFileDTO(
                f.getId(),
                f.getFileUrl(),
                f.getOriginalName(),
                f.getFileType(),
                f.getFileSize()
        )).collect(Collectors.toList()));


        return dto;
    }

    @Override
    public DuplicateCheckDTO validateStudioRegistration(StudioRegistrationRequest request, String username) {
        DuplicateCheckDTO.DuplicateCheckDTOBuilder builder = DuplicateCheckDTO.builder();
        UserEntity currentUser = userRepository.findByUsername(username)
                .or(() -> userRepository.findByEmail(username))
                .orElse(null);

        if (request.getStudioName() != null && !request.getStudioName().isBlank()) {
            builder.nameExists(businessProfileRepository.existsByNameIgnoreCase(request.getStudioName().trim()));
        }
        if (request.getLicenseNumber() != null && !request.getLicenseNumber().isBlank()) {
            builder.licenseNumberExists(businessProfileRepository.existsByLicenseNumber(request.getLicenseNumber().trim()));
        }
        if (request.getPhone() != null && !request.getPhone().isBlank()) {
            boolean takenByAnother = false;
            List<UserEntity> existingUsers = userRepository.findByPhone(request.getPhone());
            for (UserEntity user : existingUsers) {
                if (!user.getId().equals(currentUser.getId())) {
                    takenByAnother = true;
                }
            }
            builder.phoneExists(takenByAnother);
        }
        if (request.getWebsite() != null && !request.getWebsite().isBlank()) {
            builder.websiteExists(businessProfileRepository.existsByWebsiteIgnoreCase(request.getWebsite().trim()));
        }
        if (request.getFacebook() != null && !request.getFacebook().isBlank()) {
            builder.facebookExists(businessProfileRepository.existsByFacebookIgnoreCase(request.getFacebook().trim()));
        }
        if (request.getInstagram() != null && !request.getInstagram().isBlank()) {
            builder.instagramExists(businessProfileRepository.existsByInstagramIgnoreCase(request.getInstagram().trim()));
        }
        if (request.getTiktok() != null && !request.getTiktok().isBlank()) {
            builder.tiktokExists(businessProfileRepository.existsByTiktokIgnoreCase(request.getTiktok().trim()));
        }

        // main address
        if (notBlank(request.getProvince()) && notBlank(request.getDistrict()) && notBlank(request.getWard()) && notBlank(request.getAddress())) {
            boolean existsInLocations = businessLocationRepository
                    .existsByProvinceIgnoreCaseAndDistrictIgnoreCaseAndWardIgnoreCaseAndAddressLineIgnoreCase(
                            request.getProvince().trim(), request.getDistrict().trim(), request.getWard().trim(), request.getAddress().trim()
                    );
            boolean existsInProfiles = businessProfileRepository
                    .existsByProvinceIgnoreCaseAndDistrictIgnoreCaseAndWardIgnoreCaseAndAddressIgnoreCase(
                            request.getProvince().trim(), request.getDistrict().trim(), request.getWard().trim(), request.getAddress().trim()
                    );
            builder.mainAddressExists(existsInLocations || existsInProfiles);
        }

        List<Integer> dups = new ArrayList<>();
        Set<String> seenKeys = new HashSet<>();
        String mainKey = null;
        if (notBlank(request.getProvince()) && notBlank(request.getDistrict()) && notBlank(request.getWard()) && notBlank(request.getAddress())) {
            mainKey = addressKey(request.getProvince(), request.getDistrict(), request.getWard(), request.getAddress());
            seenKeys.add(mainKey);
        }
        if (request.getBranches() != null) {
            for (int i = 0; i < request.getBranches().size(); i++) {
                BranchAddressDTO b = request.getBranches().get(i);
                if (b == null) continue;
                if (notBlank(b.getProvince()) && notBlank(b.getDistrict()) && notBlank(b.getWard()) && notBlank(b.getAddressLine())) {
                    String key = addressKey(b.getProvince(), b.getDistrict(), b.getWard(), b.getAddressLine());
                    if (!seenKeys.add(key)) {
                        dups.add(i);
                    }
                    boolean ex = businessLocationRepository
                            .existsByProvinceIgnoreCaseAndDistrictIgnoreCaseAndWardIgnoreCaseAndAddressLineIgnoreCase(
                                    b.getProvince().trim(), b.getDistrict().trim(), b.getWard().trim(), b.getAddressLine().trim()
                            );
                    if (ex) dups.add(i);
                }
            }
        }
        builder.duplicateBranchIndexes(dups);
        return builder.build();
    }


    private String emptyToNull(String v) {
        return (v == null || v.isBlank()) ? null : v.trim();
    }

    private String normalizeText(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s.trim(), Normalizer.Form.NFD);
        return n.replaceAll("\\p{InCombiningDiacriticalMarks}+", "").toLowerCase();
    }

    private String addressKey(String province, String district, String ward, String addr) {
        return normalizeText(province) + "|" + normalizeText(district) + "|" + normalizeText(ward) + "|" + normalizeText(addr);
    }

    @Transactional
    public VerificationApplicationEntity createStudioApplication(
            StudioRegistrationRequest request,
            String username
    ) {

        UserEntity currentUser = userRepository.findByUsername(username)
                .or(() -> userRepository.findByEmail(username))
                .orElseThrow(() -> new BusinessException("User not found"));

        Long currentUserId = currentUser.getId();

        // --------------------------------------------------
        // 1. CHECK TRÙNG SỐ ĐIỆN THOẠI
        // --------------------------------------------------
        if (notBlank(request.getPhone())) {
            List<UserEntity> existingUsers = userRepository.findByPhone(request.getPhone());

            for (UserEntity user : existingUsers) {
                if (!user.getId().equals(currentUserId)) {
                    throw new ConflictException("Số điện thoại đã được sử dụng (nghiêm cấm trùng).");
                }
            }
        }

        // --------------------------------------------------
        // 2. CHECK TRÙNG TÊN STUDIO
        // --------------------------------------------------
        if (notBlank(request.getStudioName())) {
            businessProfileRepository
                    .findByNameIgnoreCase(request.getStudioName().trim())
                    .ifPresent(existingProfile -> {
                        if (!existingProfile.getUser().getId().equals(currentUserId)) {
                            throw new ConflictException("Tên studio này đã tồn tại");
                        }
                    });
        }

        // --------------------------------------------------
        // 3. CHECK TRÙNG ĐỊA CHỈ
        // --------------------------------------------------
        if (notBlank(request.getProvince())
                && notBlank(request.getDistrict())
                && notBlank(request.getWard())
                && notBlank(request.getAddress())) {

            String prov = request.getProvince().trim();
            String dist = request.getDistrict().trim();
            String ward = request.getWard().trim();
            String addr = request.getAddress().trim();

            businessProfileRepository
                    .findByProvinceIgnoreCaseAndDistrictIgnoreCaseAndWardIgnoreCaseAndAddressIgnoreCase(
                            prov, dist, ward, addr
                    )
                    .ifPresent(existingProfile -> {
                        if (!existingProfile.getUser().getId().equals(currentUserId)) {
                            throw new ConflictException(
                                    "Địa chỉ chính này đã tồn tại cho một studio khác"
                            );
                        }
                    });

            var locations = businessLocationRepository
                    .findByProvinceIgnoreCaseAndDistrictIgnoreCaseAndWardIgnoreCaseAndAddressLineIgnoreCase(
                            prov, dist, ward, addr
                    );

            boolean takenByAnother = locations.stream().anyMatch(loc ->
                    !loc.getBusinessProfile().getUser().getId().equals(currentUserId)
            );

            if (takenByAnother) {
                throw new ConflictException(
                        "Địa chỉ này đã tồn tại (là chi nhánh) của một studio khác"
                );
            }
        }

        // --------------------------------------------------
        // 4. CHECK ĐƠN CŨ + QUYẾT ĐỊNH TẠO MỚI HAY KHÔNG
        // --------------------------------------------------
        Optional<VerificationApplicationEntity> existingOpt =
                applicationRepository.findByUserId(currentUserId);

        VerificationApplicationEntity application;

        if (existingOpt.isPresent()) {
            VerificationApplicationEntity existing = existingOpt.get();

            if (existing.getStatus() == ApplicationStatus.PENDING.getValue()
                    || existing.getStatus() == ApplicationStatus.APPROVED.getValue()) {
                throw new ConflictException("Bạn đã có đơn đang chờ/đã được duyệt");
            }


            application = new VerificationApplicationEntity();

        } else {
            application = new VerificationApplicationEntity();
        }

        // --------------------------------------------------
        // 5. BUILD BRANCHES JSON
        // --------------------------------------------------
        String branchesJson = null;
        if (request.getBranches() != null && !request.getBranches().isEmpty()) {
            try {
                branchesJson = new ObjectMapper()
                        .writeValueAsString(request.getBranches());
            } catch (Exception ignored) {
            }
        }

        // --------------------------------------------------
        // 6. SET DATA CHO ĐƠN
        // --------------------------------------------------
        application.setUser(currentUser);
        application.setApplicationType(RoleType.ROLE_STUDIO);
        application.setFullName(request.getOwnerFullName());
        application.setPhoneNumber(request.getPhone());
        application.setPortfolioUrl(request.getWebsite());
        application.setBio(null);
        application.setProvince(request.getProvince());
        application.setDistrict(request.getDistrict());
        application.setWard(request.getWard());
        application.setAddress(request.getAddress());
        application.setStatus(ApplicationStatus.PENDING.getValue());

        application.setStudioName(request.getStudioName());
        application.setWebsite(request.getWebsite());
        application.setFacebook(request.getFacebook());
        application.setInstagram(request.getInstagram());
        application.setTiktok(request.getTiktok());
        application.setLicenseNumber(request.getLicenseNumber());
        application.setBranchesJson(branchesJson);

        // --------------------------------------------------
        // 7. SAVE (LUÔN INSERT KHI REJECTED)
        // --------------------------------------------------
        return applicationRepository.save(application);
    }


    // Trong ApplicationService
    public void submitStudioRegistration(
            StudioRegistrationRequest request,
            String username,
            List<MultipartFile> files
    ) throws IOException {
        VerificationApplicationEntity application = createStudioApplication(request, username);
        List<ApplicationFileEntity> fileEntities =
                businessProfileDocumentService.uploadFiles(application, files);

        application.setFiles(fileEntities);
    }

    private boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }

    @Transactional
    public VerificationApplicationEntity updateStudioApplication(
            StudioRegistrationRequest request,
            String username,
            List<MultipartFile> files
    )
    {
        UserEntity user = userRepository.findByUsername(username)
                .or(() -> userRepository.findByEmail(username))
                .orElseThrow(() -> new BusinessException("User not found"));

        // 1️⃣ BẮT BUỘC: đã có studio APPROVED
        VerificationApplicationEntity approvedApp =
                applicationRepository
                        .findByUserIdAndStatus(
                                user.getId(),
                                ApplicationStatus.APPROVED.getValue()
                        )
                        .orElseThrow(() ->
                                new BusinessException("Studio chưa được duyệt")
                        );

        // 2️⃣ TẠO ĐƠN UPDATE (KHÔNG GHI ĐÈ)
        VerificationApplicationEntity updateApp =
                new VerificationApplicationEntity();

        updateApp.setUser(user);
        updateApp.setApplicationType(RoleType.ROLE_STUDIO); // phân biệt
        updateApp.setStatus(ApplicationStatus.PENDING.getValue());

        // copy dữ liệu cũ + override cái user sửa
        updateApp.setStudioName(request.getStudioName());
        updateApp.setPhoneNumber(request.getPhone());
        updateApp.setWebsite(request.getWebsite());
        updateApp.setFacebook(request.getFacebook());
        updateApp.setInstagram(request.getInstagram());
        updateApp.setTiktok(request.getTiktok());
        updateApp.setLicenseNumber(request.getLicenseNumber());


        return applicationRepository.save(updateApp);
    }

}
