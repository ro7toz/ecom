package com.wok.app.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.stereotype.Service;

import com.wok.app.dto.ProductDto;
import com.wok.app.exception.wrapper.ProductNotFoundException;
import com.wok.app.helper.ProductMappingHelper;
import com.wok.app.repository.ProductRepository;
import com.wok.app.service.ProductService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

	private final ProductRepository productRepository;

	@Override
	public List<ProductDto> findAll() {
		log.info("*** ProductDto List, service; fetch all products *");
		return this.productRepository.findAll()
				.stream()
				.map(ProductMappingHelper::map)
				.distinct()
				.collect(Collectors.toUnmodifiableList());
	}

	@Override
	public ProductDto findById(final Integer productId) {
		log.info("*** ProductDto, service; fetch product by id *");
		return this.productRepository.findById(productId)
				.map(ProductMappingHelper::map)
				.orElseThrow(
						() -> new ProductNotFoundException(String.format("Product with id: %d not found", productId)));
	}

	@Override
	public ProductDto save(final ProductDto productDto) {
		log.info("*** ProductDto, service; save product *");
		return ProductMappingHelper.map(this.productRepository
				.save(ProductMappingHelper.map(productDto)));
	}

	@Override
	public ProductDto update(final ProductDto productDto) {
		log.info("*** ProductDto, service; update product *");
		return ProductMappingHelper.map(this.productRepository
				.save(ProductMappingHelper.map(productDto)));
	}

	@Override
	public ProductDto update(final Integer productId, final ProductDto productDto) {
		log.info("*** ProductDto, service; update product with productId *");
		return ProductMappingHelper.map(this.productRepository
				.save(ProductMappingHelper.map(this.findById(productId))));
	}

	@Override
	public void deleteById(final Integer productId) {
		log.info("*** Void, service; delete product by id *");
		this.productRepository.delete(ProductMappingHelper
				.map(this.findById(productId)));
	}

	@Override
	public void reduceStock(final Integer productId, final Integer quantity) {
		log.info("*** Void, service; reduce stock for product id: {}, quantity: {} *", productId, quantity);
		var product = this.productRepository.findById(productId)
				.orElseThrow(
						() -> new ProductNotFoundException(String.format("Product with id: %d not found", productId)));

		if (product.getQuantity() < quantity) {
			throw new RuntimeException("Insufficient stock for product id: " + productId);
		}

		product.setQuantity(product.getQuantity() - quantity);
		this.productRepository.save(product);
	}

	@Override
	public void restoreStock(final Integer productId, final Integer quantity) {
		log.info("*** Void, service; restore stock for product id: {}, quantity: {} *", productId, quantity);
		var product = this.productRepository.findById(productId)
				.orElseThrow(
						() -> new ProductNotFoundException(String.format("Product with id: %d not found", productId)));

		product.setQuantity(product.getQuantity() + quantity);
		this.productRepository.save(product);
	}

}
