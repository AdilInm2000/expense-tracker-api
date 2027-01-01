package com.expensetracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.mockito.Mockito.lenient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.util.ReflectionTestUtils;

import com.expensetracker.dto.CategorySummaryDTO;
import com.expensetracker.dto.ExpenseRequestDTO;
import com.expensetracker.dto.ExpenseResponseDTO;
import com.expensetracker.dto.MonthlySummaryDTO;
import com.expensetracker.exception.ExpenseNotFoundException;
import com.expensetracker.model.Expense;
import com.expensetracker.model.ExpenseCategory;
import com.expensetracker.model.User;
import com.expensetracker.repository.ExpenseRepository;

import com.expensetracker.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
/**
 * Unit tests for ExpenseService.
 * The repository is mocked, so no Spring context and no database are needed.
 */
@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest
{
	@Mock
	private UserRepository userRepository;

	@Mock
	private ExpenseRepository expenseRepository;

	@InjectMocks
	private ExpenseService expenseService;

	private final User alice =
			new User("Alice", "alice@example.com", "password123");

	private final User testUser =
	        new User("John", "john@example.com", "password123");

	// ---------- helpers ----------

	// The entity has no setId(), so we set the generated id by reflection
	private Expense expense(Long id, String description, String amount,
	                        ExpenseCategory category, LocalDate date)
	{
		User user = testUser;
	    Expense expense = new Expense(
	        description,
	        new BigDecimal(amount),
	        category,
	        date,
	        user
	    );

	    ReflectionTestUtils.setField(expense, "id", id);

	    return expense;
	}

	private void authenticateAs(String email)
	{
	    UsernamePasswordAuthenticationToken authentication =
	            new UsernamePasswordAuthenticationToken(
	                    email,
	                    null,
	                    Collections.emptyList()
	            );

	    SecurityContextHolder.getContext().setAuthentication(authentication);
	}

	@BeforeEach
	void setUp()
	{
	    authenticateAs("john@example.com");

	    ReflectionTestUtils.setField(testUser, "id", 1L);

	    lenient().when(userRepository.findByEmail("john@example.com"))
	            .thenReturn(Optional.of(testUser));
	}

	private ExpenseRequestDTO request(String description, String amount,
									  ExpenseCategory category, LocalDate date)
	{
		return new ExpenseRequestDTO(description, new BigDecimal(amount), category, date);
	}

	// ---------- createExpense ----------

	@Test
	@DisplayName("createExpense saves the entity built from the request and returns the saved data")
	void createExpense_validRequest_savesAndReturnsResponse()
	{
		LocalDate date = LocalDate.of(2026, 12, 1);
		ExpenseRequestDTO request = request("Pizza", "12.50", ExpenseCategory.FOOD, date);
		when(expenseRepository.save(any(Expense.class)))
				.thenReturn(expense(1L, "Pizza", "12.50", ExpenseCategory.FOOD, date));

		ExpenseResponseDTO response = expenseService.createExpense(request);

		// what was handed to the repository
		ArgumentCaptor<Expense> captor = ArgumentCaptor.forClass(Expense.class);
		verify(expenseRepository).save(captor.capture());
		Expense saved = captor.getValue();
		assertThat(saved.getDescription()).isEqualTo("Pizza");
		assertThat(saved.getAmount()).isEqualByComparingTo("12.50");
		assertThat(saved.getCategory()).isEqualTo(ExpenseCategory.FOOD);
		assertThat(saved.getDate()).isEqualTo(date);

		// what the caller gets back
		assertThat(response.id()).isEqualTo(1L);
		assertThat(response.description()).isEqualTo("Pizza");
		assertThat(response.amount()).isEqualByComparingTo("12.50");
		assertThat(response.category()).isEqualTo(ExpenseCategory.FOOD);
		assertThat(response.date()).isEqualTo(date);
	}

	// ---------- getAllExpenses ----------

	@Test
	@DisplayName("getAllExpenses returns a page of mapped expenses")
	void getAllExpenses_withData_returnsMappedList()
	{
	    PageRequest pageable = PageRequest.of(0, 10);

	    when(expenseRepository.findAllByUserId(testUser.getId(), pageable))
	    .thenReturn(new PageImpl<>(List.of(
	            expense(1L, "Pizza", "12.50", ExpenseCategory.FOOD, LocalDate.of(2026, 12, 1)),
	            expense(2L, "Bus", "1.50", ExpenseCategory.TRANSPORT, LocalDate.of(2026, 12, 2))
	    )));

	    Page<ExpenseResponseDTO> result = expenseService.getAllExpenses(pageable);

	    assertThat(result.getContent()).hasSize(2);
	    assertThat(result.getContent()).extracting("description")
	                                  .containsExactly("Pizza", "Bus");
	    assertThat(result.getContent()).extracting("id")
	                                  .containsExactly(1L, 2L);
	}

	@Test
	@DisplayName("getAllExpenses returns an empty page when there are no expenses")
	void getAllExpenses_noData_returnsEmptyPage()
	{
	    PageRequest pageable = PageRequest.of(0, 10);

	    when(expenseRepository.findAllByUserId(testUser.getId(), pageable))
	            .thenReturn(new PageImpl<>(List.of()));

	    Page<ExpenseResponseDTO> result = expenseService.getAllExpenses(pageable);

	    assertThat(result.getContent()).isEmpty();
	    assertThat(result.getTotalElements()).isZero();
	}

	// ---------- getExpensesByCategory ----------

	@Test
	@DisplayName("getExpensesByCategory returns the expenses of that category")
	void getExpensesByCategory_existingCategory_returnsMappedList()
	{
		when(expenseRepository.findByUserIdAndCategory(testUser.getId(), ExpenseCategory.FOOD))
        .thenReturn(List.of(
				expense(1L, "Pizza", "12.50", ExpenseCategory.FOOD, LocalDate.of(2026, 12, 1)),
				expense(3L, "Groceries", "40.00", ExpenseCategory.FOOD, LocalDate.of(2026, 12, 3))));

		List<ExpenseResponseDTO> result = expenseService.getExpensesByCategory(ExpenseCategory.FOOD);

		assertThat(result).hasSize(2);
		assertThat(result).allMatch(dto -> dto.category() == ExpenseCategory.FOOD);
	}

	// ---------- getExpenseById ----------

	@Test
	@DisplayName("getExpenseById returns the expense when it exists")
	void getExpenseById_existingId_returnsExpense()
	{
		when(expenseRepository.findById(1L)).thenReturn(Optional.of(
				expense(1L, "Pizza", "12.50", ExpenseCategory.FOOD, LocalDate.of(2026, 12, 1))));

		ExpenseResponseDTO result = expenseService.getExpenseById(1L);

		assertThat(result.id()).isEqualTo(1L);
		assertThat(result.description()).isEqualTo("Pizza");
	}

	@Test
	@DisplayName("getExpenseById throws ExpenseNotFoundException when the id does not exist")
	void getExpenseById_missingId_throwsNotFound()
	{
		when(expenseRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> expenseService.getExpenseById(99L))
				.isInstanceOf(ExpenseNotFoundException.class)
				.hasMessageContaining("99");
	}

	// ---------- deleteExpense ----------

	@Test
	@DisplayName("deleteExpense deletes the expense when it belongs to the current user")
	void deleteExpense_existingId_deletes()
	{
	    Expense existing = expense(
	            1L, "Pizza", "12.50",
	            ExpenseCategory.FOOD,
	            LocalDate.of(2026, 12, 1)
	    );

	    when(expenseRepository.findById(1L))
	            .thenReturn(Optional.of(existing));

	    expenseService.deleteExpense(1L);

	    verify(expenseRepository).delete(existing);
	}

	@Test
	@DisplayName("deleteExpense throws when the expense does not exist")
	void deleteExpense_missingId_throwsNotFoundAndDoesNotDelete()
	{
	    when(expenseRepository.findById(99L))
	            .thenReturn(Optional.empty());

	    assertThatThrownBy(() -> expenseService.deleteExpense(99L))
	            .isInstanceOf(ExpenseNotFoundException.class)
	            .hasMessageContaining("99");

	    verify(expenseRepository, never()).delete(any(Expense.class));
	}

	// ---------- updateExpense ----------

	@Test
	@DisplayName("updateExpense overwrites every field of the existing expense")
	void updateExpense_existingId_updatesAllFields()
	{
		Expense existing = expense(1L, "Pizza", "12.50", ExpenseCategory.FOOD, LocalDate.of(2026, 12, 1));
		LocalDate newDate = LocalDate.of(2026, 12, 5);
		ExpenseRequestDTO request = request("Train ticket", "25.00", ExpenseCategory.TRAVEL, newDate);
		when(expenseRepository.findById(1L)).thenReturn(Optional.of(existing));
		when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> invocation.getArgument(0));

		ExpenseResponseDTO result = expenseService.updateExpense(1L, request);

		assertThat(result.id()).isEqualTo(1L);
		assertThat(result.description()).isEqualTo("Train ticket");
		assertThat(result.amount()).isEqualByComparingTo("25.00");
		assertThat(result.category()).isEqualTo(ExpenseCategory.TRAVEL);
		assertThat(result.date()).isEqualTo(newDate);
		verify(expenseRepository).save(existing);
	}

	@Test
	@DisplayName("updateExpense throws and saves nothing when the id does not exist")
	void updateExpense_missingId_throwsNotFoundAndDoesNotSave()
	{
		when(expenseRepository.findById(99L)).thenReturn(Optional.empty());
		ExpenseRequestDTO request = request("Pizza", "12.50", ExpenseCategory.FOOD, LocalDate.of(2026, 12, 1));

		assertThatThrownBy(() -> expenseService.updateExpense(99L, request))
				.isInstanceOf(ExpenseNotFoundException.class)
				.hasMessageContaining("99");

		verify(expenseRepository, never()).save(any());
	}

	@Test
	@DisplayName("updateExpense throws when the expense belongs to another user")
	void updateExpense_otherUsersExpense_throwsNotFoundAndDoesNotSave()
	{
	    User anotherUser = new User(
	            "Alice", "alice@example.com", "password123"
	    );

	    ReflectionTestUtils.setField(anotherUser, "id", 2L);

	    Expense anotherUsersExpense = new Expense(
	            "Shopping",
	            new BigDecimal("50.00"),
	            ExpenseCategory.SHOPPING,
	            LocalDate.of(2026, 12, 1),
	            anotherUser
	    );

	    ReflectionTestUtils.setField(anotherUsersExpense, "id", 99L);

	    when(expenseRepository.findById(99L))
	            .thenReturn(Optional.of(anotherUsersExpense));

	    ExpenseRequestDTO request = request(
	            "New shopping",
	            "75.00",
	            ExpenseCategory.SHOPPING,
	            LocalDate.of(2026, 12, 5)
	    );

	    assertThatThrownBy(() -> expenseService.updateExpense(99L, request))
	            .isInstanceOf(ExpenseNotFoundException.class)
	            .hasMessageContaining("99");

	    verify(expenseRepository, never()).save(any(Expense.class));
	}

	// ---------- getExpensesByDateRange ----------

	@Test
	@DisplayName("getExpensesByDateRange passes the dates to the repository and maps the result")
	void getExpensesByDateRange_returnsMappedList()
	{
		LocalDate start = LocalDate.of(2026, 12, 1);
		LocalDate end = LocalDate.of(2026, 12, 31);
		when(expenseRepository.findByUserIdAndDateBetween(testUser.getId(), start, end))
		.thenReturn(List.of(
				expense(1L, "Pizza", "12.50", ExpenseCategory.FOOD, LocalDate.of(2026, 12, 10))));

		List<ExpenseResponseDTO> result = expenseService.getExpensesByDateRange(start, end);

		assertThat(result).hasSize(1);
		assertThat(result.get(0).description()).isEqualTo("Pizza");
	}

	// ---------- getMonthlySummary ----------

	@Test
	@DisplayName("getMonthlySummary sums the amounts and counts the expenses of the month")
	void getMonthlySummary_withExpenses_returnsTotalAndCount()
	{
	    YearMonth month = YearMonth.of(2026, 12);

	    when(expenseRepository.findByUserIdAndDateBetween(
	            testUser.getId(),
	            LocalDate.of(2026, 12, 1),
	            LocalDate.of(2026, 12, 31)))
	            .thenReturn(List.of(
	                    expense(1L, "Pizza", "12.50", ExpenseCategory.FOOD, LocalDate.of(2026, 12, 1)),
	                    expense(2L, "Bus", "1.50", ExpenseCategory.TRANSPORT, LocalDate.of(2026, 12, 2)),
	                    expense(3L, "Groceries", "40.25", ExpenseCategory.FOOD, LocalDate.of(2026, 12, 3))));

	    MonthlySummaryDTO summary = expenseService.getMonthlySummary(month);

	    assertThat(summary.month()).isEqualTo(month);
	    assertThat(summary.totalExpenses()).isEqualByComparingTo("54.25");
	    assertThat(summary.numberOfExpenses()).isEqualTo(3);
	}

	@Test
	@DisplayName("getMonthlySummary returns zero total and zero count for a month without expenses")
	void getMonthlySummary_noExpenses_returnsZero()
	{
	    YearMonth month = YearMonth.of(2026, 11);

	    when(expenseRepository.findByUserIdAndDateBetween(
	            testUser.getId(),
	            LocalDate.of(2026, 11, 1),
	            LocalDate.of(2026, 11, 30)))
	            .thenReturn(List.of());

	    MonthlySummaryDTO summary = expenseService.getMonthlySummary(month);

	    assertThat(summary.totalExpenses()).isEqualByComparingTo(BigDecimal.ZERO);
	    assertThat(summary.numberOfExpenses()).isZero();
	}

	@Test
	@DisplayName("getMonthlySummary uses the real last day of the month (February, non-leap year)")
	void getMonthlySummary_february_usesLastDayOfMonth()
	{
	    when(expenseRepository.findByUserIdAndDateBetween(
	            testUser.getId(),
	            LocalDate.of(2026, 2, 1),
	            LocalDate.of(2026, 2, 28)))
	            .thenReturn(List.of());

	    expenseService.getMonthlySummary(YearMonth.of(2026, 2));

	    verify(expenseRepository).findByUserIdAndDateBetween(
	            testUser.getId(),
	            LocalDate.of(2026, 2, 1),
	            LocalDate.of(2026, 2, 28));
	}

	// ---------- getExpensesByAmountRange ----------

	@Test
	@DisplayName("getExpensesByAmountRange returns the expenses inside the range")
	void getExpensesByAmountRange_validRange_returnsMappedList()
	{
		BigDecimal low = new BigDecimal("10.00");
		BigDecimal high = new BigDecimal("50.00");
		when(expenseRepository.findByUserIdAndAmountBetween(
		        testUser.getId(), low, high))
		        .thenReturn(List.of(
		                expense(1L, "Pizza", "12.50", ExpenseCategory.FOOD,
		                        LocalDate.of(2026, 12, 1))));
		List<ExpenseResponseDTO> result = expenseService.getExpensesByAmountRange(low, high);

		assertThat(result).hasSize(1);
		assertThat(result.get(0).amount()).isEqualByComparingTo("12.50");
	}

	@Test
	@DisplayName("getExpensesByAmountRange accepts min equal to max")
	void getExpensesByAmountRange_equalBounds_isAllowed()
	{
		BigDecimal amount = new BigDecimal("10.00");
		when(expenseRepository.findByUserIdAndAmountBetween(
		        testUser.getId(), amount, amount))
		        .thenReturn(List.of());
		assertThat(expenseService.getExpensesByAmountRange(amount, amount)).isEmpty();
	}

	@Test
	@DisplayName("getExpensesByAmountRange throws IllegalArgumentException when min is greater than max")
	void getExpensesByAmountRange_minGreaterThanMax_throwsAndSkipsRepository()
	{
		BigDecimal low = new BigDecimal("50.00");
		BigDecimal high = new BigDecimal("10.00");

		assertThatThrownBy(() -> expenseService.getExpensesByAmountRange(low, high))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("Minimum amount");

		verify(expenseRepository, never())
			.findByUserIdAndAmountBetween(any(), any(), any());
	}

	@Test
	@DisplayName("getExpensesByAmountRange compares by value, so 10.0 and 10.00 are treated as equal")
	void getExpensesByAmountRange_sameValueDifferentScale_isAllowed()
	{
		BigDecimal low = new BigDecimal("10.0");
		BigDecimal high = new BigDecimal("10.00");
		when(expenseRepository.findByUserIdAndAmountBetween(
		        testUser.getId(), low, high))
		        .thenReturn(List.of());

		assertThat(expenseService.getExpensesByAmountRange(low, high)).isEmpty();
	}

	// ---------- getCategorySummary ----------

	@Test
	@DisplayName("getCategorySummary returns one summary per category with total and count")
	void getCategorySummary_multipleCategories_groupsTotalsAndCounts()
	{
		when(expenseRepository.findAllByUserId(testUser.getId())).thenReturn(List.of(
				expense(1L, "Pizza", "12.50", ExpenseCategory.FOOD, LocalDate.of(2026, 12, 1)),
				expense(2L, "Bus", "1.50", ExpenseCategory.TRANSPORT, LocalDate.of(2026, 12, 2)),
				expense(3L, "Groceries", "40.25", ExpenseCategory.FOOD, LocalDate.of(2026, 12, 3))));

		List<CategorySummaryDTO> result = expenseService.getCategorySummary();

		// the order of a HashMap is not guaranteed, so compare through a map
		Map<ExpenseCategory, CategorySummaryDTO> byCategory = result.stream()
				.collect(Collectors.toMap(CategorySummaryDTO::category, Function.identity()));

		assertThat(byCategory).hasSize(2);
		assertThat(byCategory.get(ExpenseCategory.FOOD).totalExpenses()).isEqualByComparingTo("52.75");
		assertThat(byCategory.get(ExpenseCategory.FOOD).numberOfExpenses()).isEqualTo(2);
		assertThat(byCategory.get(ExpenseCategory.TRANSPORT).totalExpenses()).isEqualByComparingTo("1.50");
		assertThat(byCategory.get(ExpenseCategory.TRANSPORT).numberOfExpenses()).isEqualTo(1);
	}

	@Test
	@DisplayName("getCategorySummary does not return categories that have no expenses")
	void getCategorySummary_categoryWithoutExpenses_isNotListed()
	{
		when(expenseRepository.findAllByUserId(testUser.getId())).thenReturn(List.of(
				expense(1L, "Pizza", "12.50", ExpenseCategory.FOOD, LocalDate.of(2026, 12, 1))));

		List<CategorySummaryDTO> result = expenseService.getCategorySummary();

		assertThat(result).extracting(CategorySummaryDTO::category)
						  .containsExactly(ExpenseCategory.FOOD);
	}

	@Test
	@DisplayName("getCategorySummary returns an empty list when there are no expenses")
	void getCategorySummary_noExpenses_returnsEmptyList()
	{
		when(expenseRepository.findAllByUserId(testUser.getId())).thenReturn(List.of());

		assertThat(expenseService.getCategorySummary()).isEmpty();
	}

	@Test
	@DisplayName("getCategorySummary adds amounts exactly, without double rounding errors (0.1 + 0.2)")
	void getCategorySummary_decimalAmounts_sumIsExact()
	{
		when(expenseRepository.findAllByUserId(testUser.getId())).thenReturn(List.of(
				expense(1L, "A", "0.10", ExpenseCategory.OTHER, LocalDate.of(2026, 12, 1)),
				expense(2L, "B", "0.20", ExpenseCategory.OTHER, LocalDate.of(2026, 12, 1))));

		List<CategorySummaryDTO> result = expenseService.getCategorySummary();

		assertThat(result.get(0).totalExpenses()).isEqualByComparingTo("0.30");
	}

	// ---------- getExpensesByCategoryAndMonth ----------

	@Test
	@DisplayName("getExpensesByCategoryAndMonth filters by category and by the first/last day of the month")
	void getExpensesByCategoryAndMonth_returnsMappedList()
	{
		YearMonth month = YearMonth.of(2026, 12);
		when(expenseRepository.findByUserIdAndCategoryAndDateBetween(
		        testUser.getId(),
		        ExpenseCategory.FOOD,
		        LocalDate.of(2026, 12, 1),
		        LocalDate.of(2026, 12, 31)))
		        .thenReturn(List.of(
		                expense(1L, "Pizza", "12.50",
		                        ExpenseCategory.FOOD,
		                        LocalDate.of(2026, 12, 10))));

		List<ExpenseResponseDTO> result = expenseService.getExpensesByCategoryAndMonth(ExpenseCategory.FOOD, month);

		assertThat(result).hasSize(1);
		assertThat(result.get(0).category()).isEqualTo(ExpenseCategory.FOOD);
	}

	@Test
	void getExpenseById_throwsExceptionWhenExpenseBelongsToAnotherUser()
	{
	    Expense aliceExpense = new Expense(
	            "Shopping",
	            new BigDecimal("50.00"),
	            ExpenseCategory.SHOPPING,
	            LocalDate.of(2026, 12, 20),
	            alice
	    );

	    ReflectionTestUtils.setField(alice, "id", 2L);
	    ReflectionTestUtils.setField(aliceExpense, "id", 100L);

	    // John is authenticated (already configured in @BeforeEach)
	    when(expenseRepository.findById(100L))
	            .thenReturn(Optional.of(aliceExpense));

	    // Act & Assert
	    assertThatThrownBy(() -> expenseService.getExpenseById(100L))
	            .isInstanceOf(ExpenseNotFoundException.class);
	}
}