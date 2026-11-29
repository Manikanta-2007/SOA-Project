
package com.elibrary.borrow;

import com.elibrary.borrow.controller.BorrowController;
import com.elibrary.borrow.entity.Borrow;
import com.elibrary.borrow.repository.BorrowRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.lang.reflect.Constructor;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BorrowControllerTest {

    @Mock
    private BorrowRepository borrowRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private BorrowController borrowController;

    private Borrow borrow;

    @BeforeEach
    void setUp() {
        borrow = new Borrow(
                1L,
                10L,
                LocalDate.now(),
                null
        );
        borrow.setBorrowId(100L);
    }

    // Helper to create the controller's private response records
    private Object createRecord(
            String recordName,
            Class<?>[] parameterTypes,
            Object... values) throws Exception {

        Class<?> recordClass = Class.forName(
                "com.elibrary.borrow.controller.BorrowController$"
                        + recordName
        );

        Constructor<?> constructor =
                recordClass.getDeclaredConstructor(parameterTypes);

        constructor.setAccessible(true);

        return constructor.newInstance(values);
    }

    @Test
    void testGetAllBorrows() {

        when(borrowRepository.findAll())
                .thenReturn(List.of(borrow));

        List<Borrow> result =
                borrowController.getAllBorrows();

        assertEquals(1, result.size());
        assertEquals(100L, result.get(0).getBorrowId());
    }

    @Test
    void testGetBorrowById() {

        when(borrowRepository.findById(100L))
                .thenReturn(Optional.of(borrow));

        ResponseEntity<Borrow> response =
                borrowController.getBorrowById(100L);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(100L, response.getBody().getBorrowId());
    }

    @Test
    void testGetBorrowByIdNotFound() {

        when(borrowRepository.findById(200L))
                .thenReturn(Optional.empty());

        ResponseEntity<Borrow> response =
                borrowController.getBorrowById(200L);

        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    void testCreateBorrowWithMissingFields() {

        Borrow invalidBorrow = new Borrow();

        ResponseEntity<?> response =
                borrowController.createBorrow(invalidBorrow);

        assertEquals(400, response.getStatusCode().value());

        verifyNoInteractions(restTemplate);
        verify(borrowRepository, never()).save(any());
    }

    @Test
    void testCreateBorrowWithFutureIssueDate() {

        Borrow invalidBorrow = new Borrow(
                1L,
                10L,
                LocalDate.now().plusDays(1),
                null
        );

        ResponseEntity<?> response =
                borrowController.createBorrow(invalidBorrow);

        assertEquals(400, response.getStatusCode().value());

        verifyNoInteractions(restTemplate);
    }

    @Test
    void testCreateBorrowWithReturnDateAlreadySet() {

        Borrow invalidBorrow = new Borrow(
                1L,
                10L,
                LocalDate.now(),
                LocalDate.now()
        );

        ResponseEntity<?> response =
                borrowController.createBorrow(invalidBorrow);

        assertEquals(400, response.getStatusCode().value());

        verifyNoInteractions(restTemplate);
    }

    @Test
    void testCreateBorrowSuccessfully() throws Exception {

        Object bookResponse = createRecord(
                "BookResponse",
                new Class<?>[]{
                        Long.class,
                        String.class,
                        String.class,
                        Integer.class,
                        Integer.class
                },
                10L,
                "Java Programming",
                "Author",
                5,
                3
        );

        doReturn(bookResponse)
                .when(restTemplate)
                .getForObject(
                        eq("http://BOOK-SERVICE/books/{id}"),
                        any(Class.class),
                        eq(10L)
                );

        when(borrowRepository.save(any(Borrow.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<?> response =
                borrowController.createBorrow(borrow);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());

        verify(restTemplate).put(
                eq("http://BOOK-SERVICE/books/{id}"),
                any(),
                eq(10L)
        );

        verify(borrowRepository).save(any(Borrow.class));
    }

    @Test
    void testDeleteBorrowSuccessfully() {

        when(borrowRepository.existsById(100L))
                .thenReturn(true);

        ResponseEntity<Void> response =
                borrowController.deleteBorrow(100L);

        assertEquals(204, response.getStatusCode().value());

        verify(borrowRepository).deleteById(100L);
    }

    @Test
    void testDeleteBorrowNotFound() {

        when(borrowRepository.existsById(200L))
                .thenReturn(false);

        ResponseEntity<Void> response =
                borrowController.deleteBorrow(200L);

        assertEquals(404, response.getStatusCode().value());

        verify(borrowRepository, never()).deleteById(anyLong());
    }
}
