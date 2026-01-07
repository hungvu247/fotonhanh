package com.fotonhanh.service.serviceImpl;

import com.fotonhanh.entity.*;
import com.fotonhanh.model.cart.AddToCartDTO;
import com.fotonhanh.model.cart.CartDTO;
import com.fotonhanh.model.cart.ExtraServicePackageCartDTO;
import com.fotonhanh.model.cart.ServicePackageCartDTO;
import com.fotonhanh.model.common.BusinessException;
import com.fotonhanh.repository.*;
import com.fotonhanh.service.CartService;
import com.fotonhanh.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class CartServiceImpl implements CartService {
    private final CartRepository cartRepository;
    private final ServicePackageRepository servicePackageRepository;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final ServiceCartRepository cartItemRepository;
    private final ExtraServiceRepository extraServiceRepository;
    private static final Logger logger = LoggerFactory.getLogger(CartServiceImpl.class);

    @Override
    @Transactional
    public void addToCart(List<AddToCartDTO> payload, String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity user = userRepository.getFirstByUsername(username);
        CartEntity cartEntity = cartRepository.getFirstByCustomerId(user.getId());

        if (cartEntity == null) {
            cartEntity = new CartEntity();
            cartEntity.setCustomer(user);
            cartEntity.setCartItems(new ArrayList<>());
        } else if (cartEntity.getCartItems() == null) {
            cartEntity.setCartItems(new ArrayList<>());
        }
        List<ServiceCartEntity> currentCartItems = cartEntity.getCartItems();
        List<ServiceCartEntity> cache = new ArrayList<>();
        for (AddToCartDTO newItem : payload) {
            if (newItem.getStartScheduleDate() != null && newItem.getEndScheduleDate() != null) {
                if (!newItem.getStartScheduleDate().before(newItem.getEndScheduleDate())) {
                    throw new RuntimeException("Thời gian bắt đầu phải nhỏ hơn thời gian kết thúc");
                }
            }
            ServicePackageEntity servicePackage = servicePackageRepository.findById(newItem.getServicePackageId())
                    .orElseThrow(() -> new RuntimeException("không tồn tại dịch vụ " + newItem.getServicePackageId()));
            if (newItem.getStartScheduleDate() != null && newItem.getEndScheduleDate() != null) {
                long newStart = newItem.getStartScheduleDate().getTime();
                long newEnd = newItem.getEndScheduleDate().getTime();

                for (ServiceCartEntity existingItem : currentCartItems) {

                    if (existingItem.getServicePackage().getPackageId().equals(servicePackage.getPackageId())) {

                        if (existingItem.getStartScheduleDate() != null && existingItem.getEndScheduleDate() != null) {
                            long existingStart = existingItem.getStartScheduleDate().getTime();
                            long existingEnd = existingItem.getEndScheduleDate().getTime();
                            boolean isOverlapping = (newStart < existingEnd) && (newEnd > existingStart);
                            if (isOverlapping) {
                                throw new BusinessException(
                                        "Dịch vụ bạn chọn  bị trùng với lịch đã có trong giỏ "
                                );
                            }
                        }
                    }
                }
            }
            ServiceCartEntity serviceCartEntity = ServiceCartEntity.builder()
                    .cart(cartEntity)
                    .servicePackage(servicePackage)
                    .startScheduleDate(newItem.getStartScheduleDate())
                    .endScheduleDate(newItem.getEndScheduleDate())
                    .build();
            if (!newItem.getExtraServicePackageId().isEmpty()) {
                Set<ExtraServiceEntity> extraServiceEntities = extraServiceRepository.findByExtraServiceIdIn(newItem.getExtraServicePackageId());
                serviceCartEntity.setSelectedExtraServices(extraServiceEntities);
            }
            cache.add(serviceCartEntity);

        }
        currentCartItems.addAll(cache);
        cartRepository.save(cartEntity);
        logger.debug("Add to cart successfully with overlap check");
    }

    @Override
    public void delete(List<Long> payload, String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity user = userRepository.getFirstByUsername(username);
        CartEntity cartEntity = cartRepository.getFirstByCustomerId(user.getId());
        if (cartEntity == null) {
            throw new BusinessException("Chưa có giỏ hàng");
        }
        List<ServiceCartEntity> serviceCartEntities = cartEntity.getCartItems();
        boolean removed = serviceCartEntities.removeIf(item ->
                payload.contains(item.getId())
        );
        if (removed) {
            cartRepository.save(cartEntity);
        }
    }

    @Override
    public void updateCart(List<AddToCartDTO> payload, String token) {
        CartEntity cartEntity = cartRepository.getFirstByCreatedBy(token);
        if (cartEntity == null) {
            throw new BusinessException("Chưa có giỏ hàng");
        }
        List<ServiceCartEntity> serviceCartEntities = new ArrayList<>();
        for (AddToCartDTO data : payload) {
            ServiceCartEntity serviceCartEntity = cartItemRepository.getFirstById(data.getId());
            serviceCartEntity.setStartScheduleDate(data.getStartScheduleDate() == null ? null : data.getStartScheduleDate());
            serviceCartEntity.setEndScheduleDate(data.getEndScheduleDate() == null ? null : data.getEndScheduleDate());
            if (data.getServicePackageId() != null) {
                ServicePackageEntity servicePackageEntity = servicePackageRepository.findById(data.getServicePackageId()).orElse(null);
                serviceCartEntity.setServicePackage(servicePackageEntity);
            }
            serviceCartEntities.add(serviceCartEntity);
        }
        cartItemRepository.saveAll(serviceCartEntities);
    }

    @Override
    public CartDTO getCart(String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity user = userRepository.getFirstByUsername(username);
        CartEntity cartEntity = cartRepository.getFirstByCustomerId(user.getId());
        CartDTO result = new CartDTO();
        result.setId(cartEntity.getCartId());
        List<ServicePackageCartDTO> servicePackageCartDTOS = new ArrayList<>();
        for (ServiceCartEntity serviceCartEntity : cartEntity.getCartItems()) {
            ServicePackageCartDTO data = ServicePackageCartDTO.builder()
                    .id(serviceCartEntity.getId())
                    .image(serviceCartEntity.getServicePackage()
                            .getImages()
                            .stream()
                            .filter(img -> Boolean.TRUE.equals(img.getIsPrimary()))
                            .map(ServicePackageImageEntity::getImageUrl)
                            .findFirst()
                            .orElse(null))
                    .price(serviceCartEntity.getServicePackage().getPrice().doubleValue())
                    .deposit(serviceCartEntity.getServicePackage().getDeposit().doubleValue())
                    .name(serviceCartEntity.getServicePackage().getName())
                    .servicePackageId(serviceCartEntity.getServicePackage().getPackageId())
                    .startScheduleDate(serviceCartEntity.getStartScheduleDate())
                    .endScheduleDate(serviceCartEntity.getEndScheduleDate())
                    .providerName(
                            serviceCartEntity.getServicePackage().getTypeServicePackage().getBusinessProfile().getName() != null ?
                                    serviceCartEntity.getServicePackage().getTypeServicePackage().getBusinessProfile().getName() :
                                    serviceCartEntity.getServicePackage().getCreatedBy())
                    .providerId(serviceCartEntity.getServicePackage().getTypeServicePackage().getBusinessProfile().getUserId())
                    .usernameProvider(serviceCartEntity.getServicePackage().getTypeServicePackage().getBusinessProfile().getUser().getUsername() != null ?
                            serviceCartEntity.getServicePackage().getTypeServicePackage().getBusinessProfile().getUser().getUsername() :
                            serviceCartEntity.getServicePackage().getCreatedBy())
                    .extraServices(serviceCartEntity.getSelectedExtraServices().stream()
                            .map(extra -> new ExtraServicePackageCartDTO(
                                    extra.getExtraServiceId(),
                                    extra.getName(),
                                    extra.getPrice()
                            ))
                            .collect(Collectors.toSet()))
                    .build();
            servicePackageCartDTOS.add(data);
        }
        result.setServicePackages(servicePackageCartDTOS);
        return result;
    }

    @Override
    public Long getNumberInCart(String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        UserEntity user = userRepository.getFirstByUsername(username);
        CartEntity cartEntity = cartRepository.getFirstByCustomerId(user.getId());
        return cartRepository.countByCartId(cartEntity.getCartId());
    }
}
