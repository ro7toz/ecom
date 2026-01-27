package com.wok.app.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.wok.app.constant.AppConstant;
import com.wok.app.domain.id.OrderItemId;
import com.wok.app.dto.OrderDto;
import com.wok.app.dto.OrderItemDto;
import com.wok.app.dto.ProductDto;
import com.wok.app.exception.wrapper.OrderItemNotFoundException;
import com.wok.app.helper.OrderItemMappingHelper;
import com.wok.app.repository.OrderItemRepository;
import com.wok.app.service.OrderItemService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class OrderItemServiceImpl implements OrderItemService {

	private final OrderItemRepository orderItemRepository;
	private final RestTemplate restTemplate;

	@Override
	public List<OrderItemDto> findAll() {
		log.info("*** OrderItemDto List, service; fetch all orderItems *");
		return this.orderItemRepository.findAll()
				.stream()
				.map(OrderItemMappingHelper::map)
				.map(o -> {
					o.setProductDto(
							this.restTemplate.getForObject(AppConstant.DiscoveredDomainsApi.PRODUCT_SERVICE_API_URL
									+ "/" + o.getProductDto().getProductId(), ProductDto.class));
					o.setOrderDto(this.restTemplate.getForObject(
							AppConstant.DiscoveredDomainsApi.ORDER_SERVICE_API_URL + "/" + o.getOrderDto().getOrderId(),
							OrderDto.class));
					return o;
				})
				.distinct()
				.collect(Collectors.toUnmodifiableList());
	}

	@Override
	public OrderItemDto findById(final OrderItemId orderItemId) {
		log.info("*** OrderItemDto, service; fetch orderItem by id *");
		return this.orderItemRepository.findById(orderItemId)
				.map(OrderItemMappingHelper::map)
				.map(o -> {
					o.setProductDto(
							this.restTemplate.getForObject(AppConstant.DiscoveredDomainsApi.PRODUCT_SERVICE_API_URL
									+ "/" + o.getProductDto().getProductId(), ProductDto.class));
					o.setOrderDto(this.restTemplate.getForObject(
							AppConstant.DiscoveredDomainsApi.ORDER_SERVICE_API_URL + "/" + o.getOrderDto().getOrderId(),
							OrderDto.class));
					return o;
				})
				.orElseThrow(() -> new OrderItemNotFoundException(
						String.format("OrderItem with id: %s not found", orderItemId)));
	}

	@Override
	public OrderItemDto save(final OrderItemDto orderItemDto) {
		log.info("*** OrderItemDto, service; save orderItem *");

		// 1. Reduce stock in Product Service (Distributed Operation)
		try {
			String reduceStockUrl = AppConstant.DiscoveredDomainsApi.PRODUCT_SERVICE_API_URL
					+ "/" + orderItemDto.getProductId()
					+ "/reduce-stock/" + orderItemDto.getOrderedQuantity();
			this.restTemplate.put(reduceStockUrl, null);
			log.info("*** Stock reduced for product {} by quantity {} *",
					orderItemDto.getProductId(), orderItemDto.getOrderedQuantity());
		} catch (Exception e) {
			log.error("Failed to reduce stock for product {}: {}",
					orderItemDto.getProductId(), e.getMessage());
			throw new RuntimeException("Failed to reduce stock: " + e.getMessage(), e);
		}

		// 2. Save Order Item locally
		try {
			return OrderItemMappingHelper.map(this.orderItemRepository
					.save(OrderItemMappingHelper.map(orderItemDto)));
		} catch (Exception e) {
			log.error("Failed to save order item globally, initiating compensation: {}", e.getMessage());

			// 3. Compensation: Restore stock (Undoing step 1)
			try {
				String restoreStockUrl = AppConstant.DiscoveredDomainsApi.PRODUCT_SERVICE_API_URL
						+ "/" + orderItemDto.getProductId()
						+ "/restore-stock/" + orderItemDto.getOrderedQuantity();
				this.restTemplate.put(restoreStockUrl, null);
				log.info("*** Stock restored for product {} by quantity {} due to local failure *",
						orderItemDto.getProductId(), orderItemDto.getOrderedQuantity());
			} catch (Exception compensationError) {
				log.error("SAGA CRITICAL FAILURE: Could not restore stock for product {}: {}",
						orderItemDto.getProductId(), compensationError.getMessage());
			}

			throw new RuntimeException("Transaction failed and was compensated: " + e.getMessage(), e);
		}
	}

	@Override
	public OrderItemDto update(final OrderItemDto orderItemDto) {
		log.info("*** OrderItemDto, service; update orderItem *");
		return OrderItemMappingHelper.map(this.orderItemRepository
				.save(OrderItemMappingHelper.map(orderItemDto)));
	}

	@Override
	public void deleteById(final OrderItemId orderItemId) {
		log.info("*** Void, service; delete orderItem by id *");
		this.orderItemRepository.deleteById(orderItemId);
	}

}
