package pu.fmi.modelrent.homework.hw2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pu.fmi.modelrent.exception.ModelRentException;
import pu.fmi.modelrent.external.BillingService;
import pu.fmi.modelrent.external.NotificationService;
import pu.fmi.modelrent.external.PaymentDeclinedException;
import pu.fmi.modelrent.model.Client;
import pu.fmi.modelrent.model.Job;
import pu.fmi.modelrent.model.enums.JobStatus;
import pu.fmi.modelrent.model.enums.Role;
import pu.fmi.modelrent.repository.ModelRepository;
import pu.fmi.modelrent.service.JobService;
import pu.fmi.modelrent.service.PriceCalculator;

/**
 * Домашна работа 2: Поддръжката на ModelRent.
 *
 * <p>
 * Всички тестове от домашното се пишат в този клас. Полетата, анотациите,
 * {@code @BeforeEach} и помощните методи ги добавяте вие. Пример за тест към
 * тикет: {@link TicketExampleTest}.
 */

@ExtendWith(MockitoExtension.class)
class JobServiceTicketsTest {
	private JobService jobService;
	private ModelRepository modelRepository;
	private PriceCalculator priceCalculator;
	
	@Mock
	private NotificationService notificationService;
	@Mock
	private BillingService billingService;

	@BeforeEach
	void setup() {
		modelRepository = new ModelRepository();
		priceCalculator = new PriceCalculator();
		jobService = new JobService(modelRepository, priceCalculator, notificationService, billingService);
	}
	
	/*
	 * 1. Тестовете се бавят, защото методът completeJob извиква в тялото си
	 * реалните методи - charge() - Изтегля сумата от картата на клиента, send() -
	 * Изпраща съобщение на клиента, а в тях е симулирано забавяне от 2 и 1.5
	 * секунди.
	 * 2. Причината поради която някои тестове се провалят е, че веднъж
	 * BillingService избира от 1/10 шанс да даде - PaymentDeclinedException, който
	 * completedJob метода прихваща като ModelRentException.
	*/
	
	@RepeatedTest(value = 50, name = "Опит {currentRepetition} от {totalRepetitions}")
	@Execution(ExecutionMode.CONCURRENT)
	void completeJobTest() {
		Client ana = new Client("Ана", Role.STUDENT);
		Job job = jobService.submitJob(ana, "maritsa-small-1", 10_000L);
		
		jobService.startJob(job.getId());
		jobService.completeJob(job.getId());
		
		assertThat(job.getStatus()).isEqualTo(JobStatus.COMPLETED);
		assertThat(job.getModel().isBusy()).isEqualTo(false);
		assertThat(ana.getUsedTokensThisMonth()).isEqualTo(10_000L);
		
		String expectedMessage = String.format("Job #%d completed", job.getId());
		verify(billingService).charge(ana, job.getPrice());
		verify(notificationService).send(ana, expectedMessage);
	}
	
	// Тикет #101
	/*
	 * НЕОСНОВАТЕЛНО - При отказ на картата completedJob метода хвърля грешка "Payment declined", 
	 * токените ѝ не се изразходват и съобщение от notificationService не бива направено. 
	*/
	@Test
	void TestTicket_101() {
		Client ana = new Client("Ана", Role.STUDENT);
		Job job = jobService.submitJob(ana, "maritsa-small-1", 10_000L);
		jobService.startJob(job.getId());
		
		doThrow(new PaymentDeclinedException("Card declined")).when(billingService).charge(ana, job.getPrice());
		assertThatThrownBy(() -> jobService.completeJob(job.getId()))
			.isExactlyInstanceOf(ModelRentException.class)
			.hasMessage("Payment declined");
		
		assertThat(job.getStatus()).isEqualTo(JobStatus.RUNNING);
		assertThat(job.getModel().isBusy()).isEqualTo(true);
		assertThat(ana.getUsedTokensThisMonth()).isEqualTo(0L);
		assertThat(ana.getUsedTokensThisMonth()).isNotEqualTo(10_000L);
		
		verifyNoInteractions(notificationService);
	}
	
	// Тикет #102
	/*
	 * НЕОСНОВАТЕЛНО - Мария казва, че е направен опит за плащане, но реално такъв няма.
	*/
	@Test
	void TestTicket_102() {
		Client maria = new Client("Мария", Role.PHD);
		Job job = jobService.submitJob(maria, "rodopi-large-1", 1);
		
		assertThat(job.getPrice()).isEqualByComparingTo(new BigDecimal("0.00"));
		
		jobService.startJob(job.getId());
		jobService.completeJob(job.getId());
		assertThat(job.getStatus()).isEqualTo(JobStatus.COMPLETED);
		
		verify(billingService, never()).charge(eq(maria), any());
		verifyNoInteractions(billingService);
		
		String expectedMessage = String.format("Job #%d completed", job.getId());
		verify(notificationService).send(maria, expectedMessage);
	}
	
	// Тикет #103
	/*
	 * НЕОСНОВАТЕЛНО - Не се изпраща имейл, но задачата се отбелязва като приключена, 
	 * затова има таксуване с цената на задачата.
	*/
	@Test
	void TestTicket_103() {
		Client georgi = new Client("Георги", Role.PARTNER);
		Job job = jobService.submitJob(georgi, "trakia-medium-1", 10_000L);
		jobService.startJob(job.getId());
		
		assertThat(job.getPrice()).isGreaterThan(new BigDecimal("0.00"));
		doThrow(new RuntimeException("Имейл сървърът не работи.")).when(notificationService).send(eq(georgi), any());
		
		assertThatNoException().isThrownBy(() -> jobService.completeJob(job.getId()));
		
		assertThat(job.getStatus()).isEqualTo(JobStatus.COMPLETED);
		assertThat(job.getModel().isBusy()).isFalse();
		assertThat(georgi.getUsedTokensThisMonth()).isEqualTo(10_000L);
		
		verify(billingService).charge(georgi, job.getPrice());
		String expectedMessage = String.format("Job #%d completed", job.getId());
		verify(notificationService).send(georgi, expectedMessage);
	}

	// Тикет #104
	/*
	 * НЕОСНОВАТЕЛНО - Защото наистина billingService.charge се вика два пъти, 
	 * но задачата не се отбелязва като приключена, 
	 * това се случва само веднъж и съответно заплатанета сума е за едно повикване на completeJob.
	*/
	@Test
	void TestTicket_104() {
		Client ana = new Client("Ана", Role.STUDENT);
		Job job = jobService.submitJob(ana, "maritsa-small-1", 500L);
	    jobService.startJob(job.getId());
		
		assertThat(job.getPrice()).isGreaterThan(new BigDecimal("0.00"));
		
		doThrow(new PaymentDeclinedException("Card declined"))
			.doNothing()
			.when(billingService)
			.charge(ana, job.getPrice());
		
		assertThatThrownBy(() -> jobService.completeJob(job.getId()))
			.isExactlyInstanceOf(ModelRentException.class)
			.hasMessage("Payment declined");
		
		assertThat(job.getStatus()).isEqualTo(JobStatus.RUNNING);
		assertThat(job.getModel().isBusy()).isTrue();
		assertThat(ana.getUsedTokensThisMonth()).isEqualTo(0L);
		verify(notificationService, never()).send(eq(ana), any());
		
		assertThatNoException().isThrownBy(() -> jobService.completeJob(job.getId()));
		
		assertThat(job.getStatus()).isEqualTo(JobStatus.COMPLETED);
		assertThat(job.getModel().isBusy()).isFalse();
		assertThat(ana.getUsedTokensThisMonth()).isEqualTo(500L);
		
		verify(billingService, times(2)).charge(eq(ana), eq(job.getPrice()));
		String expectedMessage = String.format("Job #%d completed", job.getId());
		verify(notificationService, times(1)).send(eq(ana), eq(expectedMessage));
	}

	// Тикет #105
	/*
	 * ОСНОВАТЕЛНО - Системата прави точно каквото трябва, не таксува, 
	 * но completedJob отчита един използван токен от квотата ѝ.
	*/
	@Test
	void TestTicket_105() {
		Client maria = new Client("Мария", Role.PHD);
		Job job = jobService.submitJob(maria, "rodopi-large-1", 1);
		jobService.startJob(job.getId());
		
		assertThat(job.getPrice()).isEqualByComparingTo(new BigDecimal("0.00"));
		
		jobService.completeJob(job.getId());
		assertThat(job.getStatus()).isEqualTo(JobStatus.COMPLETED);
		assertThat(maria.getUsedTokensThisMonth()).isEqualTo(1L);
		
		verifyNoInteractions(billingService);
	}
}