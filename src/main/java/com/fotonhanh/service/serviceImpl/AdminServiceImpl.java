package com.fotonhanh.service.serviceImpl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fotonhanh.constant.ApplicationStatus;
import com.fotonhanh.constant.EmailEnum;
import com.fotonhanh.constant.FileType;
import com.fotonhanh.constant.VerificationLevel;
import com.fotonhanh.entity.*;
import com.fotonhanh.model.AdminApplicationSearchDto;
import com.fotonhanh.model.ApplicationFileDTO;
import com.fotonhanh.model.ApplicationSummaryDTO;
import com.fotonhanh.model.SearchStudioDto;
import com.fotonhanh.model.common.BusinessException;
import com.fotonhanh.model.studio.BranchAddressDTO;
import com.fotonhanh.repository.BusinessProfileRepository;
import com.fotonhanh.repository.RoleRepository;
import com.fotonhanh.repository.UserRepository;
import com.fotonhanh.repository.VerificationApplicationRepository;
import com.fotonhanh.service.AdminService;
import com.fotonhanh.service.EmailService;
import com.fotonhanh.util.JwtUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.Join;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.CacheManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final VerificationApplicationRepository verificationApplicationRepository;
    private final BusinessProfileRepository businessProfileRepository;
    private final CacheManager cacheManager;
    private final EmailService emailService;
    private final JwtUtil jwtUtil;
    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public void approveUpdateApplication(Long applicationId, String adminUsername) {

        VerificationApplicationEntity app = verificationApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new BusinessException("Application not found"));

        // 1. Chỉ cho duyệt đơn PENDING
        if (app.getStatus() != ApplicationStatus.PENDING.getValue()) {
            throw new BusinessException("Đơn không ở trạng thái chờ duyệt");
        }

        // 2. User PHẢI đã có profile trước đó
        BusinessProfileEntity profile = businessProfileRepository
                .findFirstByUserId(app.getUser().getId())
                .orElseThrow(() -> new BusinessException("Studio chưa có hồ sơ"));

        // 3. Đánh dấu đơn được duyệt
        app.setStatus(ApplicationStatus.APPROVED.getValue());
        verificationApplicationRepository.save(app);

        // 4. APPLY dữ liệu mới từ đơn → profile (CHỈ APPLY FIELD CÓ TRONG ĐƠN)
        if (app.getStudioName() != null) profile.setName(app.getStudioName());
        if (app.getPhoneNumber() != null) profile.setPhone(app.getPhoneNumber());
        if (app.getProvince() != null) profile.setProvince(app.getProvince());
        if (app.getDistrict() != null) profile.setDistrict(app.getDistrict());
        if (app.getWard() != null) profile.setWard(app.getWard());
        if (app.getAddress() != null) profile.setAddress(app.getAddress());
        if (app.getFacebook() != null) profile.setFacebook(app.getFacebook());
        if (app.getInstagram() != null) profile.setInstagram(app.getInstagram());
        if (app.getTiktok() != null) profile.setTiktok(app.getTiktok());
        if (app.getWebsite() != null) profile.setWebsite(app.getWebsite());

        // 5. 🔥 TÍNH LẠI VERIFICATION LEVEL
        VerificationLevel newLevel = determineVerificationLevel(app, profile);
        profile.setVerificationLevel(newLevel);

        // 6. Lưu profile
        businessProfileRepository.save(profile);
    }


    @Override
    @Transactional
    public void approveApplication(Long applicationId, String reviewerName) {
        // ==============================================
        // BƯỚC 1: LOAD DỮ LIỆU BAN ĐẦU
        // ==============================================
        VerificationApplicationEntity application =
                verificationApplicationRepository.findByIdWithFiles(applicationId)
                        .orElseThrow(() -> new BusinessException("Application not found"));

        Long userId = application.getUser().getId();

        UserEntity reviewer = userRepository.findByUsername(reviewerName)
                .or(() -> userRepository.findByEmail(reviewerName))
                .orElseThrow(() -> new BusinessException("Reviewer not found"));

        // ==============================================
        // BƯỚC 2: XÁC ĐỊNH ROLE CẦN THÊM
        // ==============================================
        String targetRoleName = application.getApplicationType() != null
                && "ROLE_STUDIO".equals(application.getApplicationType().name())
                ? "ROLE_STUDIO"
                : "ROLE_PHOTOGRAPHER";

        RoleEntity role = roleRepository.findByName(targetRoleName)
                .orElseThrow(() -> new BusinessException("Role not found"));

        // ==============================================
        // BƯỚC 3: CẬP NHẬT USER (NATIVE QUERY)
        // ==============================================
        if (application.getPhoneNumber() != null && !application.getPhoneNumber().isBlank()) {
            userRepository.updatePhoneDirectly(userId, application.getPhoneNumber());
        }

        try {
            userRepository.addRoleDirectly(userId, role.getId());
        } catch (Exception ignored) {
            // Role đã tồn tại, bỏ qua
        }

        // ==============================================
        // BƯỚC 4: FLUSH & CLEAR
        // ==============================================
        entityManager.flush();
        entityManager.clear();

        // ==============================================
        // BƯỚC 5: LOAD USER VÀ PROFILE VỚI LOCK
        // ==============================================
        UserEntity user = entityManager.find(UserEntity.class, userId, LockModeType.PESSIMISTIC_READ);
        if (user == null) {
            throw new BusinessException("User not found");
        }

        // Tìm hoặc tạo profile với lock
        BusinessProfileEntity profile = findOrCreateProfileWithLock(userId, user);

        // ==============================================
        // BƯỚC 6: MAP DỮ LIỆU VÀ LƯU PROFILE
        // ==============================================
        mapApplicationToProfile(profile, application, user);

        // Merge để Hibernate track lại entity
        profile = entityManager.merge(profile);
        entityManager.flush();

        // ==============================================
        // BƯỚC 7: CẬP NHẬT APPLICATION STATUS
        // ==============================================
        VerificationApplicationEntity appToUpdate = entityManager.find(
                VerificationApplicationEntity.class,
                applicationId,
                LockModeType.PESSIMISTIC_READ
        );

        if (appToUpdate == null) {
            throw new BusinessException("Application not found");
        }

        appToUpdate.setStatus(ApplicationStatus.APPROVED.getValue());
        appToUpdate.setReviewedBy(reviewer.getId());
        appToUpdate.setReviewedAt(LocalDateTime.now());
        entityManager.merge(appToUpdate);
        entityManager.flush();


//=================================Gửi mail=========================
        String emailTo = user.getEmail();
        String subject = "Fotonhanh - Hồ sơ thợ ảnh của bạn đã được phê duyệt!";
        Map<String, String> variables = new HashMap<>();
        variables.put("USERNAME", user.getFullName());
        variables.put("LOGIN_URL", "https://fotonhanh.com/login?forceLogout=true");

        // 3. Gọi hàm gửi email
        try {
            emailService.sendEmailWithTemplate(emailTo, subject, EmailEnum.SEND_EMAIL_SUCCESSFULLY_REGISTER.getMessage(), variables);
        } catch (Exception e) {
            // Log lỗi nhưng không nên chặn quy trình approve nếu gửi mail thất bại (tùy nghiệp vụ)
            System.err.println("Gửi email thất bại: " + e.getMessage());
        }
//==================================================================

        // ==============================================
        // BƯỚC 8: XÓA CACHE
        // ==============================================
        evictUserRoleCache(user.getUsername());
        jwtUtil.forceLogout(user.getUsername());
    }
    private void mapApplicationToProfile(
            BusinessProfileEntity profile,
            VerificationApplicationEntity app,
            UserEntity user
    ) {

        profile.setUser(user);
        profile.setUserId(user.getId());

        String profileName = (app.getStudioName() != null && !app.getStudioName().isBlank())
                ? app.getStudioName()
                : app.getFullName();
        profile.setName(profileName);

        user.setFullName(app.getFullName());

        profile.setLinkSocial(app.getPortfolioUrl());
        profile.setPortfolioIntro(app.getBio());

        profile.setProvince(app.getProvince());
        profile.setDistrict(app.getDistrict());
        profile.setWard(app.getWard());
        profile.setAddress(app.getAddress());

        profile.setWebsite(app.getWebsite());
        profile.setFacebook(app.getFacebook());
        profile.setInstagram(app.getInstagram());
        profile.setTiktok(app.getTiktok());

        profile.setLicenseNumber(app.getLicenseNumber());
        profile.setLicenseFileUrl(app.getLicenseFileUrl());

        // 🔥 XÁC ĐỊNH LEVEL THEO FILE
        profile.setVerificationLevel(determineVerificationLevel(app, profile));

        profile.setIsVerified(true);
        profile.setStatus(true);

        processBusinessLocations(profile, app, user);
    }

    /**
     * Map dữ liệu từ VerificationApplication sang BusinessProfile
     */
    private VerificationLevel determineVerificationLevel(
            VerificationApplicationEntity app,
            BusinessProfileEntity profile
    ) {
        boolean hasPdfLicense = false;

        for (ApplicationFileEntity file : app.getFiles()) {
            // check PDF theo 2 cách cho chắc
            if (file.getFileType() == FileType.PDF ||file.getFileType()==FileType.IMAGE
                    || (file.getContentType() != null
                    && file.getContentType().equalsIgnoreCase("application/pdf"))) {
                hasPdfLicense = true;
                break;
            }
        }

        // BUSINESS_VERIFIED: có PDF + phone
        if (hasPdfLicense && app.getPhoneNumber() != null) {
            return VerificationLevel.BUSINESS_VERIFIED;
        }

        // BASIC: có contact
        if (app.getPhoneNumber() != null || app.getFacebook() != null || app.getTiktok() != null|| app.getInstagram() != null) {
            return VerificationLevel.BASIC;
        }

        return VerificationLevel.NONE;
    }


    /**
     * Tìm hoặc tạo BusinessProfile với lock ngay từ đầu
     */
    private BusinessProfileEntity findOrCreateProfileWithLock(Long userId, UserEntity user) {
        // Query trực tiếp với JPQL + lock
        List<BusinessProfileEntity> results = entityManager.createQuery(
                        "SELECT bp FROM BusinessProfileEntity bp WHERE bp.userId = :userId",
                        BusinessProfileEntity.class
                )
                .setParameter("userId", userId)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .setMaxResults(1)
                .getResultList();

        if (!results.isEmpty()) {
            return results.get(0);
        }

        // Tạo mới nếu chưa có
        BusinessProfileEntity newProfile = new BusinessProfileEntity();
        newProfile.setUser(user);
        newProfile.setUserId(userId);

        // Persist ngay để Hibernate track
        entityManager.persist(newProfile);
        entityManager.flush();

        return newProfile;
    }

    /**
     * Xử lý danh sách địa điểm kinh doanh
     */
    private void processBusinessLocations(
            BusinessProfileEntity profile,
            VerificationApplicationEntity app,
            UserEntity user) {

        if (profile.getLocations() == null) {
            profile.setLocations(new ArrayList<>());
        } else {
            profile.getLocations().clear();
        }

        if (app.getProvince() != null && app.getDistrict() != null
                && app.getWard() != null && app.getAddress() != null) {

            BusinessLocationEntity mainLocation = BusinessLocationEntity.builder()
                    .businessProfile(profile)
                    .user(user)
                    .province(app.getProvince())
                    .district(app.getDistrict())
                    .ward(app.getWard())
                    .addressLine(app.getAddress())
                    .primaryAddress(true)
                    .build();

            profile.getLocations().add(mainLocation);
        }

        if (app.getBranchesJson() != null && !app.getBranchesJson().isBlank()) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                BranchAddressDTO[] branches = mapper.readValue(
                        app.getBranchesJson(),
                        BranchAddressDTO[].class
                );

                for (BranchAddressDTO branch : branches) {
                    if (branch == null) continue;

                    BusinessLocationEntity location = BusinessLocationEntity.builder()
                            .businessProfile(profile)
                            .user(user)
                            .province(branch.getProvince())
                            .district(branch.getDistrict())
                            .ward(branch.getWard())
                            .addressLine(branch.getAddressLine())
                            .primaryAddress(false)
                            .build();

                    profile.getLocations().add(location);
                }
            } catch (Exception e) {
                System.err.println("Error parsing branches JSON: " + e.getMessage());
            }
        }
    }

    private void evictUserRoleCache(String username) {
        try {
            var cache = cacheManager.getCache("userRoles");
            if (cache != null) {
                cache.evict(username);
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    @Transactional
    public void rejectApplication(Long applicationId, String reason, String reviewerName) {
        VerificationApplicationEntity app = verificationApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new BusinessException("Application not found"));

        UserEntity reviewer = userRepository.findByUsername(reviewerName)
                .or(() -> userRepository.findByEmail(reviewerName))
                .orElseThrow(() -> new BusinessException("Reviewer not found"));

        app.setStatus(ApplicationStatus.REJECTED.getValue());
        app.setRejectionReason(reason);
        app.setReviewedBy(reviewer.getId());
        app.setReviewedAt(LocalDateTime.now());
        verificationApplicationRepository.save(app);
    }

    @Override
    public List<ApplicationSummaryDTO> getPendingApplications() {
        List<VerificationApplicationEntity> pendingApps =
                verificationApplicationRepository.findByStatus(ApplicationStatus.PENDING);
        return pendingApps.stream().map(this::toSummary).collect(Collectors.toList());
    }

    @Override
    public List<ApplicationSummaryDTO> getApplications(ApplicationStatus status) {
        List<VerificationApplicationEntity> apps = (status == null)
                ? verificationApplicationRepository.findAll()
                : verificationApplicationRepository.findByStatus(status);
        return apps.stream().map(this::toSummary).collect(Collectors.toList());
    }

    @Override
    public List<ApplicationSummaryDTO> searchApplications(AdminApplicationSearchDto filter, String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity user = userRepository.getFirstByUsername(username);

        ApplicationStatus status = null;
        if (filter != null && filter.getStatus() != null) {
            String s = filter.getStatus().trim();
            if (!s.isEmpty()) {
                try {
                    status = ApplicationStatus.valueOf(s.toUpperCase());
                } catch (IllegalArgumentException ex) {
                    throw new BusinessException("Invalid status: " + s);
                }
            }
        }

        LocalDateTime start = null;
        LocalDateTime end = null;
        if (filter != null) {
            if (filter.getFromDate() != null) {
                LocalDate d = new java.sql.Date(filter.getFromDate().getTime()).toLocalDate();
                start = d.atStartOfDay();
            }
            if (filter.getToDate() != null) {
                LocalDate d2 = new java.sql.Date(filter.getToDate().getTime()).toLocalDate();
                end = d2.atTime(LocalTime.MAX);
            }
        }
        Integer statusValue = (status != null) ? status.getValue() : null;
        Sort sort = Sort.by(Boolean.TRUE.equals(filter != null ? filter.getSortIdAsc() : null)
                ? Sort.Direction.ASC : Sort.Direction.DESC, "id");

        List<VerificationApplicationEntity> apps;
        // ✅ Mới: Duyệt qua từng Role, lấy tên ra rồi mới so sánh
        boolean isAdmin = user.getRoles().stream()
                .anyMatch(role -> role.getName().equals("ROLE_ADMIN"));

        if (isAdmin) {
            // ==========================================
            // LOGIC CHO ADMIN (Xem toàn bộ hệ thống)
            // ==========================================
            if (status != null && start != null && end != null) {
                apps = verificationApplicationRepository.findAllByStatusAndCreatedAtBetween(status, start, end, sort);
            } else if (status != null) {
                apps = verificationApplicationRepository.findByStatus(status, sort);
            } else if (start != null && end != null) {
                apps = verificationApplicationRepository.findAllByCreatedAtBetween(start, end, sort);
            } else {
                // Không lọc gì cả -> Lấy hết
                apps = verificationApplicationRepository.findAll(sort);
            }

        } else {
            // ==========================================
            // LOGIC CHO USER (Chỉ xem của chính mình)
            // ==========================================
            Long uid = user.getId();

            if (statusValue != null && start != null && end != null) {
                apps = verificationApplicationRepository.findAllByUserIdAndStatusAndCreatedAtBetween(uid, statusValue, start, end, sort);

            } else if (statusValue != null) {
                apps = verificationApplicationRepository.findAllByUserIdAndStatus(uid, statusValue, sort);

            } else if (start != null && end != null) {
                apps = verificationApplicationRepository.findAllByUserIdAndCreatedAtBetween(uid, start, end, sort);
            } else {
                apps = verificationApplicationRepository.findAllByUserId(uid, sort);
            }
        }

        return apps.stream().map(this::toSummary).collect(Collectors.toList());
    }

    // ===== Studio list (users with role + business profile) with filters =====
    @Override
    public Page<BusinessProfileEntity> searchStudios(
           SearchStudioDto filter,
            Pageable pageable) {

        Specification<BusinessProfileEntity> spec = (root, query, cb) -> cb.conjunction();
        spec = spec.and((root, query, cb) -> {
            var userJoin = root.join("user");
            var rolesJoin = userJoin.join("roles");
            return rolesJoin.get("name").in(
                    "ROLE_STUDIO",
                    "ROLE_PHOTOGRAPHER"
            );
        });


        if (filter != null) {
            if (filter.getStudioId() != null) {
                spec = spec.and((root, query, cb) -> cb.equal(root.get("userId"), filter.getStudioId()));
            }
            if (filter.getStudioName() != null && !filter.getStudioName().isBlank()) {
                String like = "%" + filter.getStudioName().trim().toLowerCase() + "%";
                spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("name")), like));
            }
            if (filter.getProvinceName() != null && !filter.getProvinceName().isBlank()) {
                spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.get("province")), filter.getProvinceName().trim().toLowerCase()));
            }
            if (filter.getDistrictName() != null && !filter.getDistrictName().isBlank()) {
                spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.get("district")), filter.getDistrictName().trim().toLowerCase()));
            }
            if (filter.getStreetName() != null && !filter.getStreetName().isBlank()) {
                String likeStreet = "%" + filter.getStreetName().trim().toLowerCase() + "%";
                spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("address")), likeStreet));
            }
            if (filter.getLicenseNumber() != null && !filter.getLicenseNumber().isBlank()) {
                String likeLic = "%" + filter.getLicenseNumber().trim().toLowerCase() + "%";
                spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("licenseNumber")), likeLic));
            }
            if (filter.getManager() != null && !filter.getManager().isBlank()) {
                String likeMng = "%" + filter.getManager().trim().toLowerCase() + "%";
                spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.join("user").get("fullName")), likeMng));
            }
            if (filter.getIsVerified() != null) {
                spec = spec.and((root, query, cb) -> cb.equal(root.get("isVerified"), filter.getIsVerified()));
            }
            if (filter.getStatus() != null) {
                spec = spec.and((root, query, cb) -> {
                    Join<BusinessProfileEntity, UserEntity> userJoin = root.join("user");
                    return cb.equal(userJoin.get("enabled"), filter.getStatus());
                });
            }
            if (filter.getRating() != null) {
                spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("ratingAvg"), filter.getRating().doubleValue()));
            }
        }

        return businessProfileRepository.findAll(spec, pageable);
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

}
