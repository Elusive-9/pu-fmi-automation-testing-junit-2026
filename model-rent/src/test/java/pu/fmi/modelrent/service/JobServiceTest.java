package pu.fmi.modelrent.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import pu.fmi.modelrent.exception.ModelRentException;
import pu.fmi.modelrent.model.Client;
import pu.fmi.modelrent.model.Job;
import pu.fmi.modelrent.model.enums.JobStatus;
import pu.fmi.modelrent.model.enums.Role;
import pu.fmi.modelrent.repository.ModelRepository;

public class JobServiceTest {
	private JobService jobService;
	private ModelRepository modelRepository;
	private PriceCalculator priceCalculator;

	@BeforeEach
	void setUp() {
		modelRepository = new ModelRepository();
		priceCalculator = new PriceCalculator();

		jobService = new JobService(modelRepository, priceCalculator);
	}

	@Test
	void testThatStudentCanCreateJobWith_10_000_tokens() {
		Client client = new Client("Iskren", Role.STUDENT);
		Job job = jobService.submitJob(client, "maritsa-small-1", 10_000);

		assertEquals(JobStatus.QUEUED, job.getStatus());
		assertEquals(10_000, job.getTokens());
		assertEquals("maritsa-small-1", job.getModel().getName());
		assertEquals(Role.STUDENT, client.getRole());
		assertEquals(0, new BigDecimal("0.50").compareTo(job.getPrice()));
	}

	@Test
	void testThatStudentCannotUseLargeModel() {
		Client client = new Client("Iskren", Role.STUDENT);
		Executable task = () -> jobService.submitJob(client, "rodopi-large-1", 10_000);
		ModelRentException exception = assertThrowsExactly(ModelRentException.class, task);
		
		assertEquals("Role does not allow this model", exception.getMessage());
	}
	
	@Test
	@DisplayName("Тествам, че студентът е надхвърлил месечния дял.")
	void testThatTheUserMonthlyQuotaHasExceeded() {
		Client client = new Client("Iskren", Role.STUDENT);
		client.addUsedTokens(150000);
		Executable task = () -> jobService.submitJob(client, "maritsa-small-1", 60_000);
		ModelRentException exception = assertThrowsExactly(ModelRentException.class, task);
		
		assertEquals("Monthly quota exceeded", exception.getMessage());
	}
	
	@Test
	@DisplayName("Тествам, че когато зададем втора задача на един и същ модел, то той хвърля грешка, че е зает.")
	void testThatWhenModelIsGivenMoreThanOneProblemAtOnceItRespondsWithExceptionBusy() {
		Client client = new Client("Iskren", Role.STUDENT);
		Job job = jobService.submitJob(client, "maritsa-small-1", 1000);
		jobService.startJob(job.getId());
		
		Job jobTwo = jobService.submitJob(client, "maritsa-small-1", 2000);
		Executable task = () -> jobService.startJob(jobTwo.getId());
		ModelRentException exception = assertThrowsExactly(ModelRentException.class, task);
		
		assertEquals("Model is busy", exception.getMessage());
	}
}
