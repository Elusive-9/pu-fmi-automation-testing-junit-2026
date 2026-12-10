package pu.fmi.modelrent.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import pu.fmi.modelrent.exception.ModelRentException;
import pu.fmi.modelrent.model.AiModel;
import pu.fmi.modelrent.model.Client;
import pu.fmi.modelrent.model.enums.ModelSize;
import pu.fmi.modelrent.model.enums.Role;
import pu.fmi.modelrent.repository.ModelRepository;

public class PriceCalculatorTest {

	private AiModel model;
	private PriceCalculator priceCalculator;
	private ModelRepository modelRepository;

	@BeforeEach
	void setUp() {
		model = new AiModel("trakia-medium-1", ModelSize.MEDIUM, new BigDecimal("0.40"));
		priceCalculator = new PriceCalculator();
		modelRepository = new ModelRepository();
	}

	@Test
	@DisplayName("PC-01")
	void testThatThePartnerHasNoDiscount() {
		BigDecimal calculatedPrice = priceCalculator.calculate(model, 10_000, Role.PARTNER);
		BigDecimal expectedPrice = new BigDecimal("4.00");
		
		assertEquals(0, expectedPrice.compareTo(calculatedPrice));
	}

	@Test
	@DisplayName("PC-02")
	void testThatTheStudentHasNoDiscount() {
		BigDecimal calculatedPrice = priceCalculator.calculate(model, 10_000, Role.STUDENT);
		BigDecimal expectedPrice = new BigDecimal("2.00");
		
		assertEquals(0, expectedPrice.compareTo(calculatedPrice));
	}

	@Test
	@DisplayName("PC-03")
	void testThatTheTeacherHasNoDiscount() {
		BigDecimal calculatedPrice = priceCalculator.calculate(model, 10_000, Role.TEACHER);
		BigDecimal expectedPrice = new BigDecimal("3.20");
		
		assertEquals(0, expectedPrice.compareTo(calculatedPrice));
	}

	@Test
	@DisplayName("PC-04")
	void testThatThePHDHasNoDiscount() {
		BigDecimal calculatedPrice = priceCalculator.calculate(model, 10_000, Role.PHD);
		BigDecimal expectedPrice = new BigDecimal("2.80");
		
		assertEquals(0, expectedPrice.compareTo(calculatedPrice));
	}

	@Test
	@DisplayName("PC-05")
	void testThatPartnerHasNoDiscountAt1000000Tokens() {
		BigDecimal calculatedPrice = priceCalculator.calculate(model, 1_000_000, Role.PARTNER);
		BigDecimal expectedPrice = new BigDecimal("400.0");
		
		assertEquals(0, expectedPrice.compareTo(calculatedPrice));
	}

	@Test
	@DisplayName("PC-06")
	void testThatPartnerHasDiscountAbove1000000Tokens() {
		BigDecimal calculatedPrice = priceCalculator.calculate(model, 1_000_001, Role.PARTNER);
		BigDecimal expectedPrice = new BigDecimal("360.0");
		
		assertEquals(0, expectedPrice.compareTo(calculatedPrice));
	}

	@Test
	@DisplayName("PC-07")
	void testThatAiModelIsRequired() {
		ModelRentException exception = assertThrows(ModelRentException.class,
				() -> priceCalculator.calculate(null, 10_000, Role.PHD));

		assertEquals("Model is required", exception.getMessage());
	}

	@Test
	@DisplayName("Тествам, че при изчисление на цената, ако липсва роля на клиент, то ще хвърлим грешка.")
	void testThatWhenRoleIsMissingItProducesAnError() {
		Client client = new Client("Iskren", null);
		AiModel model = modelRepository.findByName("maritsa-small-2");
		Executable task = () -> priceCalculator.calculate(model, 10_000, client.getRole());
		
		ModelRentException exception = assertThrowsExactly(ModelRentException.class, task);
		assertEquals("Role is required", exception.getMessage());
	}
	
	@ParameterizedTest
	@CsvSource({
		"STUDENT, 2000000, 360.00",
		"PARTNER, 1000000, 400.00",
		"PARTNER, 1000001, 360.00",
		"PHD, 	  6999999, 1764.00",
		"TEACHER, 6969696, 2007.27",
	})
	@DisplayName("Тествам, че цената се изчислява правилно за различните роли и обеми за използвани тоукъни.")
	void testThePriceIsCorrectForTheDifferentRolesAndVolumes(Role role, long tokens, BigDecimal expectedPrice) {
		
		AiModel model = modelRepository.findByName("trakia-medium-1");
		BigDecimal calculatedPrice = priceCalculator.calculate(model, tokens, role).setScale(2, RoundingMode.HALF_UP);
		assertEquals(0, expectedPrice.compareTo(calculatedPrice));
	}
}
