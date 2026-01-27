package com.wok.app.service.impl;

import com.wok.app.constant.AppConstant;
import com.wok.app.dto.CartDto;
import com.wok.app.dto.OrderDto;
import com.wok.app.dto.UserDto;
import com.wok.app.event.OrderNotificationEvent;
import com.wok.app.kafka.NotificationProducer;
import com.wok.app.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private NotificationProducer notificationProducer;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private OrderServiceImpl orderService;

    private OrderDto orderDto;
    private CartDto cartDto;

    @BeforeEach
    void setUp() {
        cartDto = new CartDto();
        cartDto.setUserId(123);

        orderDto = new OrderDto();
        orderDto.setOrderId(1);
        orderDto.setOrderFee(100.00);
        orderDto.setCartDto(cartDto);
    }

    @Test
    @DisplayName("Should save order and send notification successfully")
    void saveOrder_Success() {
        // Arrange
        when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0)); // Returns what is saved

        UserDto mockUser = new UserDto();
        mockUser.setEmail("test@user.com");
        when(restTemplate.getForObject(anyString(), eq(UserDto.class))).thenReturn(mockUser);

        // Act
        OrderDto savedOrder = orderService.save(orderDto);

        // Assert
        assertNotNull(savedOrder);
        assertEquals(100.00, savedOrder.getOrderFee());

        // Verify notification sent
        verify(notificationProducer, times(1)).sendOrderNotification(any(OrderNotificationEvent.class));
        verify(restTemplate, times(1)).getForObject(contains("/123"), eq(UserDto.class));
    }

    @Test
    @DisplayName("Should use fallback email if User Service fails")
    void saveOrder_UserServiceFailure_FallbackEmail() {
        // Arrange
        when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Simulate User Service failure
        when(restTemplate.getForObject(anyString(), eq(UserDto.class))).thenThrow(new RuntimeException("Service down"));

        // Act
        OrderDto savedOrder = orderService.save(orderDto);

        // Assert
        assertNotNull(savedOrder);

        // Verify notification still sent (with fallback logic handled inside service)
        verify(notificationProducer, times(1)).sendOrderNotification(any(OrderNotificationEvent.class));
    }

    @Test
    @DisplayName("Should continue if Notification Producer fails")
    void saveOrder_NotificationFailure_ShouldNotRollback() {
        // Arrange
        when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(restTemplate.getForObject(anyString(), eq(UserDto.class))).thenReturn(new UserDto());

        // Simulate Kafka failure
        doThrow(new RuntimeException("Kafka down")).when(notificationProducer).sendOrderNotification(any());

        // Act
        OrderDto savedOrder = orderService.save(orderDto);

        // Assert
        assertNotNull(savedOrder); // Order should still be confirmed even if notification fails
    }
}
