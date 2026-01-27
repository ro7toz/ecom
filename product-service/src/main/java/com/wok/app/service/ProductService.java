package com.wok.app.service;

import java.util.List;

import com.wok.app.dto.ProductDto;

public interface ProductService {

	List<ProductDto> findAll();

	ProductDto findById(final Integer productId);

	ProductDto save(final ProductDto productDto);

	ProductDto update(final ProductDto productDto);

	ProductDto update(final Integer productId, final ProductDto productDto);

	void deleteById(final Integer productId);

	void reduceStock(final Integer productId, final Integer quantity);

	/**
	 * Saga compensation: Restore stock that was previously reduced.
	 * Used when a downstream operation fails after stock reduction.
	 */
	void restoreStock(final Integer productId, final Integer quantity);

}
