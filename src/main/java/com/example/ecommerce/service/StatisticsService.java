package com.example.ecommerce.service;

import com.example.ecommerce.dto.OrderStatusStatsDTO;
import com.example.ecommerce.dto.RevenueOverTimeDTO;
import com.example.ecommerce.dto.StatisticsSummaryDTO;
import com.example.ecommerce.dto.TopProductDTO;
import com.example.ecommerce.enums.OrderStatus;
import com.example.ecommerce.repository.OrderDetailRepository;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatisticsService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final ProductRepository productRepository;

    public StatisticsSummaryDTO getSummary(LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal totalRevenue = orderRepository.findTotalRevenueBetweenDates(startDate, endDate);
        Long totalOrders = orderRepository.countOrdersBetweenDates(startDate, endDate);
        Long newUsers = userRepository.countByCreatedAtBetween(startDate, endDate);

        // ✅ LOGIC TÍNH TỶ LỆ HỦY ĐÃ ĐƯỢC THÊM LẠI
        Long canceledOrders = orderRepository.countByStatusAndCreatedAtBetween(OrderStatus.CANCELED, startDate, endDate);
        double cancellationRate = (totalOrders == 0) ? 0.0 : ((double) canceledOrders / totalOrders) * 100;

        // ✅ SỬA LỖI: Truyền đủ 4 tham số vào constructor
        return new StatisticsSummaryDTO(
                totalRevenue != null ? totalRevenue : BigDecimal.ZERO,
                totalOrders,
                newUsers,
                cancellationRate
        );
    }

    public List<RevenueOverTimeDTO> getRevenueOverTime(LocalDateTime startDate, LocalDateTime endDate) {
        List<Object[]> results = orderRepository.findRevenueOverTime(startDate, endDate);
        return results.stream()
                .map(result -> {
                    LocalDate date = ((Date) result[0]).toLocalDate();
                    BigDecimal revenue = (BigDecimal) result[1];
                    return new RevenueOverTimeDTO(date, revenue);
                })
                .collect(Collectors.toList());
    }

    public List<TopProductDTO> getTopSellingProducts(LocalDateTime startDate, LocalDateTime endDate, int limit) {
        return orderDetailRepository.findTopSellingProducts(startDate, endDate, PageRequest.of(0, limit));
    }

    public List<TopProductDTO> getWorstSellingProducts(LocalDateTime startDate, LocalDateTime endDate, int limit) {
        return productRepository.findLeastSellingProducts(startDate, endDate, PageRequest.of(0, limit));
    }

    public List<OrderStatusStatsDTO> getOrderStatusStats(LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.findOrderStatusStats(startDate, endDate);
    }

    public List<String> generateStrategicRecommendations(LocalDateTime startDate, LocalDateTime endDate) {
        List<String> recommendations = new ArrayList<>();

        List<TopProductDTO> topProducts = getTopSellingProducts(startDate, endDate, 3);
        List<TopProductDTO> worstProducts = getWorstSellingProducts(startDate, endDate, 3);

        if (!topProducts.isEmpty()) {
            recommendations.add("Nên nhập thêm: Sản phẩm '" + topProducts.get(0).getProductName() + "' đang có doanh số rất tốt. Hãy cân nhắc bổ sung hàng tồn kho.");
        }

        if (!worstProducts.isEmpty() && worstProducts.get(0).getTotalQuantitySold() == 0) {
            recommendations.add("Cần chú ý: Sản phẩm '" + worstProducts.get(0).getProductName() + "' không bán được sản phẩm nào trong giai đoạn này. Hãy xem xét các chiến dịch marketing hoặc chương trình giảm giá.");
        } else if (!worstProducts.isEmpty()) {
            recommendations.add("Cân nhắc giảm nhập: Sản phẩm '" + worstProducts.get(0).getProductName() + "' có doanh số thấp. Đánh giá lại vị trí trưng bày và nhu cầu thị trường.");
        }

        long totalOrders = orderRepository.countOrdersBetweenDates(startDate, endDate);
        if (totalOrders < 10) {
            recommendations.add("Tăng trưởng: Lượng đơn hàng còn thấp. Hãy thử tạo các chương trình khuyến mãi hoặc voucher để thu hút thêm khách hàng.");
        }

        return recommendations;
    }
}