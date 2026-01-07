package com.fotonhanh.service.serviceImpl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fotonhanh.entity.ServicePackageEntity;
import com.fotonhanh.repository.ServicePackageRepository;
import com.fotonhanh.service.ChatbotService;
import com.fotonhanh.util.ApiClient;
import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatbotServiceImpl implements ChatbotService {
    private final ServicePackageRepository servicePackageRepository;
    private final Client genaiClient;

    @Override
    public String answer(Map<String, String> payload) {
        String userMessage = payload.get("message");

        if (userMessage == null || userMessage.trim().isEmpty()) {
            return "Vui lòng nhập câu hỏi.";
        }

        try {
            String systemPrompt = buildSystemPrompt();

            String fullPrompt = systemPrompt + "\n\n--- CÂU HỎI CỦA KHÁCH HÀNG ---\n" + userMessage;

            GenerateContentResponse response = genaiClient.models.generateContent(
                    "gemini-2.5-flash",
                    fullPrompt,
                    null
            );
            return response.text();

        } catch (Exception e) {
            log.error("Lỗi khi gọi Gemini SDK: ", e);
            return "Hệ thống đang bận: " + e.getMessage();
        }
    }

    public String buildSystemPrompt() {
        List<ServicePackageEntity> packages = servicePackageRepository.findByActiveTrue();

        StringBuilder sb = new StringBuilder();
        sb.append("Bạn là trợ lý AI của FotoNhanh. Nhiệm vụ của bạn là tư vấn các gói chụp ảnh.\n");
        sb.append("Dưới đây là danh sách các gói dịch vụ hiện có của chúng tôi:\n\n");

        for (ServicePackageEntity pkg : packages) {
            sb.append("--- GÓI DỊCH VỤ: ").append(pkg.getName().toUpperCase()).append(" ---\n");

            if (pkg.getTypeServicePackage() != null) {
                sb.append("- Loại hình: ").append(pkg.getTypeServicePackage().getName()).append("\n");
            }

            sb.append("- Giá: ").append(pkg.getPrice()).append(" VNĐ\n");
            sb.append("- Thời lượng: ").append(pkg.getDurationMinutes()).append(" phút\n");
            sb.append("- Số lượng ảnh: ").append(pkg.getNumberOfPhotos() != null ? pkg.getNumberOfPhotos() : "Không giới hạn").append("\n");
            sb.append("- Số người tối đa: ").append(pkg.getMaxParticipants() != null ? pkg.getMaxParticipants() : "Tùy chọn").append("\n");

            String turnaround;
            if (pkg.getTurnaroundTime() != null) {
                turnaround = switch (pkg.getTurnaroundTime()) {
                    case SAME_DAY -> "Trong ngày";
                    case TWO_DAYS -> "2 ngày";
                    case ONE_WEEK -> "1 tuần";
                    case TWO_WEEKS -> "2 tuần";
                    case CUSTOM ->
                            pkg.getCustomTurnaroundTimeText() != null ? pkg.getCustomTurnaroundTimeText() : "Thỏa thuận";
                    default -> "Liên hệ";
                };
            } else {
                turnaround = "Liên hệ";
            }
            sb.append("- Thời gian trả ảnh: ").append(turnaround).append("\n");

            if (pkg.getDescription() != null) {
                sb.append("- Mô tả: ").append(pkg.getDescription()).append("\n");
            }
            if (pkg.getScopeOfWork() != null) {
                sb.append("- Phạm vi công việc: ").append(pkg.getScopeOfWork()).append("\n");
            }
            sb.append("\n");
        }

        sb.append("----------------\n");
        sb.append("HÃY TRẢ LỜI NGẮN GỌN, THÂN THIỆN, DÙNG TIẾNG VIỆT. CHỈ TRẢ LỜI DỰA TRÊN THÔNG TIN ĐÃ CUNG CẤP Ở TRÊN.");

        return sb.toString();
    }
}