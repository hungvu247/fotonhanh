package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.entity.RoleEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.mapper.PhotographerMapper;
import com.fotonhanh.model.PhotographerDTO;
import com.fotonhanh.repository.BookingRepository;
import com.fotonhanh.repository.PhotographerRepository;
import com.fotonhanh.repository.UserRepository;
import com.fotonhanh.service.PhotographerService;
import com.fotonhanh.service.ProjectService;
import com.fotonhanh.service.UserService;
import com.fotonhanh.util.JwtUtil;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PhotographerServiceImpl implements PhotographerService {
    private  final UserService userService;
    private final PhotographerRepository photographerRepository;
    private final PhotographerMapper photographerMapper;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final ProjectService projectService;
    private  final JwtUtil jwtUtil;

    @Override
    public Page<PhotographerDTO> searchPhotographers(PhotographerDTO req, Pageable pageable, String role) {
        Specification<UserEntity> spec = (root, query, cb) -> cb.conjunction();

        // chỉ lấy user có role PHOTOGRAPHER
        spec = spec.and((root, query, cb) -> {
            Join<UserEntity, RoleEntity> roles = root.join("roles", JoinType.INNER);
            return cb.equal(roles.get("name"), role); // kiểm tra trong DB
        });

        if (req.getUsername() != null && !req.getUsername().isEmpty()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("username")), "%" + req.getUsername().toLowerCase() + "%"));
        }


        if (req.getFullName() != null && !req.getFullName().isEmpty()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("fullName")), "%" + req.getFullName().toLowerCase() + "%"));
        }

        if (req.getProvince() != null && !req.getProvince().isEmpty()) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.join("businessProfile").get("province"), req.getProvince()));
        }

        if (req.getDistrict() != null && !req.getDistrict().isEmpty()) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.join("businessProfile").get("district"), req.getDistrict()));
        }

        if (req.getVerificationLevel() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.join("businessProfile").get("verificationLevel"), req.getVerificationLevel()));
        }

        if (req.getStatus() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("status"), req.getStatus()));
        }
        if (req.getRatingMin() != null && req.getRatingMin() > 0) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(
                            root.join("businessProfile").get("ratingAvg"),
                            req.getRatingMin()
                    )
            );
        }

        if (req.getRatingMax() != null && req.getRatingMax() > 0) {
            spec = spec.and((root, query, cb) ->
                    cb.lessThanOrEqualTo(
                            root.join("businessProfile").get("ratingAvg"),
                            req.getRatingMax()
                    )
            );
        }

        Page<UserEntity> photographers = photographerRepository.findAll(spec, pageable);

        List<PhotographerDTO> dtoList = photographers.getContent()
                .stream()
                .map(photographerMapper::toDto)
                .toList();

        return new PageImpl<>(dtoList, pageable, photographers.getTotalElements());
    }

    @Override
    @Transactional
    public PhotographerDTO getPhotographerDetail(Long photographerId, String token) {

        UserEntity photographerEntity = (UserEntity) userRepository.findById(photographerId)
                .orElseThrow(() -> new RuntimeException("Photographer not found with id=" + photographerId));
        Set<Integer> paymentStatus = Set.of(4);
        PhotographerDTO photographerDTO = photographerMapper.toDto(photographerEntity);
        photographerDTO.setProjects(projectService.getByPhotographerId(photographerId));

        long reviewCount = bookingRepository.countByBusinessProfile_UserIdAndStatus(photographerId, 3);
        photographerDTO.setReviewCount((int) reviewCount);
        boolean isShowInfoValue;

        if (token == null) {
            isShowInfoValue = false;
        } else {
            String username = jwtUtil.getUsernameFromToken(token);
            UserEntity userEntity = userService.getUserByUserName(username);
            isShowInfoValue = bookingRepository.existsByCustomer_IdAndBusinessProfile_UserIdAndPaymentStatusIn(userEntity.getId(), photographerId, paymentStatus);
        }

        photographerDTO.setIsShowInfo(isShowInfoValue);

        return photographerDTO;
    }

    // Trong file ServiceImpl.java

    @Override
    public Page<PhotographerDTO> getTop10byPhotograherRating() {
        Pageable topFour = PageRequest.of(0, 10);

        Page<UserEntity> topPhotographersPage = photographerRepository.findTopRatedPhotographers("ROLE_PHOTOGRAPHER", topFour);

        return topPhotographersPage.map(photographerMapper::toDto);
    }

    @Override
    public Page<PhotographerDTO> getTop10byStudioRating() {
        Pageable topFour = PageRequest.of(0, 10);

        Page<UserEntity> topPhotographersPage = photographerRepository.findTopRatedPhotographers("ROLE_STUDIO", topFour);

        return topPhotographersPage.map(photographerMapper::toDto);
    }
}