
package com.elibrary.borrow.repository;

import com.elibrary.borrow.entity.Borrow;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class BorrowRepositoryTest {

    @Autowired
    private BorrowRepository borrowRepository;

    @Test
    void testSaveAndFindBorrow() {

        Borrow borrow = new Borrow(
                1L,
                10L,
                LocalDate.now(),
                null
        );

        Borrow savedBorrow = borrowRepository.save(borrow);

        assertNotNull(savedBorrow.getBorrowId());

        Optional<Borrow> result =
                borrowRepository.findById(savedBorrow.getBorrowId());

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getUserId());
        assertEquals(10L, result.get().getBookId());
    }

    @Test
    void testFindAllBorrows() {

        Borrow borrow = new Borrow(
                2L,
                20L,
                LocalDate.now(),
                null
        );

        borrowRepository.save(borrow);

        assertTrue(borrowRepository.count() >= 1);
    }

    @Test
    void testUpdateBorrow() {

        Borrow borrow = new Borrow(
                3L,
                30L,
                LocalDate.now().minusDays(5),
                null
        );

        Borrow savedBorrow = borrowRepository.save(borrow);

        savedBorrow.setReturnDate(LocalDate.now());

        borrowRepository.save(savedBorrow);

        Optional<Borrow> updated =
                borrowRepository.findById(savedBorrow.getBorrowId());

        assertTrue(updated.isPresent());
        assertEquals(
                LocalDate.now(),
                updated.get().getReturnDate()
        );
    }

    @Test
    void testDeleteBorrow() {

        Borrow borrow = new Borrow(
                4L,
                40L,
                LocalDate.now(),
                null
        );

        Borrow savedBorrow = borrowRepository.save(borrow);

        Long id = savedBorrow.getBorrowId();

        borrowRepository.deleteById(id);

        Optional<Borrow> result =
                borrowRepository.findById(id);

        assertFalse(result.isPresent());
    }
}
