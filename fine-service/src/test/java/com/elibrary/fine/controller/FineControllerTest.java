
package com.elibrary.fine.controller;

import com.elibrary.fine.entity.Fine;
import com.elibrary.fine.repository.FineRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FineControllerTest {

    @Mock
    private FineRepository fineRepository;

    @InjectMocks
    private FineController fineController;

    // 1. Get all fines
    @Test
    void testGetAllFines() {
        List<Fine> fines = Arrays.asList(
                new Fine(101L, 20.0, "UNPAID"),
                new Fine(102L, 0.0, "PAID")
        );

        when(fineRepository.findAll()).thenReturn(fines);

        List<Fine> result = fineController.getAllFines();

        assertEquals(2, result.size());
        verify(fineRepository).findAll();
    }

    // 2. Get fine by ID - found
    @Test
    void testGetFineByIdFound() {
        Fine fine = new Fine(101L, 20.0, "UNPAID");

        when(fineRepository.findById(1L))
                .thenReturn(Optional.of(fine));

        ResponseEntity<Fine> response =
                fineController.getFineById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(fine, response.getBody());
    }

    // 3. Get fine by ID - not found
    @Test
    void testGetFineByIdNotFound() {
        when(fineRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseEntity<Fine> response =
                fineController.getFineById(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // 4. Create fine successfully
    @Test
    void testCreateFineSuccess() {
        Fine fine = new Fine(101L, 50.0, "UNPAID");

        when(fineRepository.findAllByBorrowId(101L))
                .thenReturn(Collections.emptyList());

        when(fineRepository.save(fine)).thenReturn(fine);

        ResponseEntity<?> response =
                fineController.createFine(fine);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(fine, response.getBody());
    }

    // 5. Create fine - missing required fields
    @Test
    void testCreateFineMissingFields() {
        Fine fine = new Fine(null, 50.0, "UNPAID");

        ResponseEntity<?> response =
                fineController.createFine(fine);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(fineRepository, never()).save(any(Fine.class));
    }

    // 6. Create fine - duplicate borrow ID
    @Test
    void testCreateFineDuplicate() {
        Fine fine = new Fine(101L, 50.0, "UNPAID");

        when(fineRepository.findAllByBorrowId(101L))
                .thenReturn(List.of(fine));

        ResponseEntity<?> response =
                fineController.createFine(fine);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(fineRepository, never()).save(any(Fine.class));
    }

    // 7. Calculate fine - missing request fields
    @Test
    void testCalculateFineMissingFields() throws Exception {
        ResponseEntity<?> response =
                calculate(null, null, null);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // 8. Calculate fine - return date before issue date
    @Test
    void testCalculateFineInvalidDates() throws Exception {
        ResponseEntity<?> response = calculate(
                101L,
                LocalDate.of(2026, 1, 10),
                LocalDate.of(2026, 1, 5)
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // 9. Calculate fine - returned within seven days
    @Test
    void testCalculateFineNoLateDays() throws Exception {
        LocalDate issueDate = LocalDate.of(2026, 1, 1);
        LocalDate returnDate = LocalDate.of(2026, 1, 8);

        when(fineRepository.findAllByBorrowId(101L))
                .thenReturn(Collections.emptyList());

        when(fineRepository.save(any(Fine.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<?> response =
                calculate(101L, issueDate, returnDate);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        Fine savedFine = (Fine) response.getBody();

        assertNotNull(savedFine);
        assertEquals(0.0, savedFine.getAmount());
        assertEquals("PAID", savedFine.getStatus());
    }

    // 10. Calculate fine - late return
    @Test
    void testCalculateFineLateReturn() throws Exception {
        LocalDate issueDate = LocalDate.of(2026, 1, 1);
        LocalDate returnDate = LocalDate.of(2026, 1, 11);

        when(fineRepository.findAllByBorrowId(101L))
                .thenReturn(Collections.emptyList());

        when(fineRepository.save(any(Fine.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<?> response =
                calculate(101L, issueDate, returnDate);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        Fine savedFine = (Fine) response.getBody();

        assertNotNull(savedFine);
        assertEquals(30.0, savedFine.getAmount());
        assertEquals("UNPAID", savedFine.getStatus());
    }

    // 11. Calculate fine - update existing fine
    @Test
    void testCalculateFineUpdatesExistingFine() throws Exception {
        Fine existingFine = new Fine(101L, 10.0, "UNPAID");

        when(fineRepository.findAllByBorrowId(101L))
                .thenReturn(List.of(existingFine));

        when(fineRepository.save(existingFine))
                .thenReturn(existingFine);

        ResponseEntity<?> response = calculate(
                101L,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 11)
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(30.0, existingFine.getAmount());
        assertEquals("UNPAID", existingFine.getStatus());

        verify(fineRepository).save(existingFine);
    }

    // 12. Update fine - found
    @Test
    void testUpdateFineFound() {
        Fine existingFine = new Fine(101L, 10.0, "UNPAID");
        Fine updatedFine = new Fine(102L, 50.0, "UNPAID");

        when(fineRepository.findById(1L))
                .thenReturn(Optional.of(existingFine));

        when(fineRepository.save(existingFine))
                .thenReturn(existingFine);

        ResponseEntity<Fine> response =
                fineController.updateFine(1L, updatedFine);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(102L, existingFine.getBorrowId());
        assertEquals(50.0, existingFine.getAmount());
    }

    // 13. Update fine - not found
    @Test
    void testUpdateFineNotFound() {
        Fine updatedFine = new Fine(102L, 50.0, "UNPAID");

        when(fineRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseEntity<Fine> response =
                fineController.updateFine(99L, updatedFine);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // 14. Delete fine - successful
    @Test
    void testDeleteFineSuccess() {
        when(fineRepository.existsById(1L)).thenReturn(true);

        ResponseEntity<Void> response =
                fineController.deleteFine(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(fineRepository).deleteById(1L);
    }

    // 15. Delete fine - not found
    @Test
    void testDeleteFineNotFound() {
        when(fineRepository.existsById(99L)).thenReturn(false);

        ResponseEntity<Void> response =
                fineController.deleteFine(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(fineRepository, never()).deleteById(anyLong());
    }

    // Helper: creates the controller's private FineRequest using reflection
    private ResponseEntity<?> calculate(
            Long borrowId,
            LocalDate issueDate,
            LocalDate returnDate
    ) throws Exception {

        Class<?> requestClass = Arrays.stream(
                FineController.class.getDeclaredClasses()
        ).filter(c -> c.getSimpleName().equals("FineRequest"))
         .findFirst()
         .orElseThrow();

        Constructor<?> constructor = requestClass.getDeclaredConstructor(
                Long.class,
                LocalDate.class,
                LocalDate.class
        );

        constructor.setAccessible(true);

        Object request = constructor.newInstance(
                borrowId,
                issueDate,
                returnDate
        );

        Method method = FineController.class.getDeclaredMethod(
                "calculateFine",
                requestClass
        );

        method.setAccessible(true);

        return (ResponseEntity<?>) method.invoke(
                fineController,
                request
        );
    }
}
