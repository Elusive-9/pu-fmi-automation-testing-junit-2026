package pu.fmi.modelrent.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import pu.fmi.modelrent.exception.ModelRentException;
import pu.fmi.modelrent.model.AiModel;
import pu.fmi.modelrent.model.enums.Role;
import pu.fmi.modelrent.repository.ModelRepository;

public class PriceCalculatorAssertJTest {
	private PriceCalculator priceCalculator;
	private ModelRepository modelRepository;
	private AiModel model;
	
	@BeforeEach
	void setup() {
		priceCalculator = new PriceCalculator();
		modelRepository = new ModelRepository();
		// Arrange
		model = modelRepository.findByName("trakia-medium-1");
	}
	
	@Test
	void testWithAssertJForTheFirstTime() {
		// Act
		BigDecimal calculatedPrice = priceCalculator.calculate(model, 10_000, Role.STUDENT);
		// Assert
		assertThat(calculatedPrice)
		.isEqualByComparingTo("2")
        .isEqualByComparingTo("2.0")
        .isEqualByComparingTo("2.00")
        .isNotNull()
        .isNotNegative()
		.isPositive()
	    .isGreaterThan(new BigDecimal("1.99"))
	    .isBetween(new BigDecimal("1.99"), new BigDecimal("2.01"));
	}
	
	//@Test2
	
	@Test
	void testWhenModelIsNullExceptionIsThrown() {
		assertThatThrownBy(() -> priceCalculator.calculate(null, 10_000, Role.PHD))
		.isInstanceOf(ModelRentException.class)
		.hasMessage("Model is required");
	}
	
	@Test
	void testWhenRoleIsNullExceptionIsThrown() {
		assertThatExceptionOfType(ModelRentException.class)
		.isThrownBy(() -> priceCalculator.calculate(model, 10_000, null))
		.withMessage("Role is required");
	}
	
	@Test
	void testWhenParamsArePassedExceptionIsNotThrown() {
		assertThatNoException().isThrownBy(() -> priceCalculator.calculate(model, 10_000, Role.STUDENT));
	}
	
	

}
