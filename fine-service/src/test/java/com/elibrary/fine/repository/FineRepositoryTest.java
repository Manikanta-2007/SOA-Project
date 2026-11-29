
package com.elibrary.fine.repository;

import com.elibrary.fine.entity.Fine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
class FineRepositoryTest {

    @Autowired
    private FineRepository fineRepository;

    // Clear existing records before every test
    @BeforeEach
    void setUp() {
        fineRepository.deleteAll();
    }

    // Test 1: Save and find a fine
    @Test
    void testSaveAndFindFine() {

        Fine fine = new Fine(101L, 50.0, "UNPAID");

        Fine saved = fineRepository.save(fine);

        assertNotNull(saved.getFineId());

        Optional<Fine> result =
                fineRepository.findById(saved.getFineId());

        assertTrue(result.isPresent());

        assertEquals(101L, result.get().getBorrowId());
        assertEquals(50.0, result.get().getAmount());
        assertEquals("UNPAID", result.get().getStatus());
    }

    // Test 2: Find all fines
    @Test
    void testFindAllFines() {

        fineRepository.save(
                new Fine(101L, 50.0, "UNPAID")
        );

        fineRepository.save(
                new Fine(102L, 0.0, "PAID")
        );

        List<Fine> fines = fineRepository.findAll();

        assertEquals(2, fines.size());
    }

    // Test 3: Update a fine
    @Test
    void testUpdateFine() {

        Fine fine = fineRepository.save(
                new Fine(101L, 50.0, "UNPAID")
        );

        fine.setAmount(100.0);
        fine.setStatus("UNPAID");

        Fine updated = fineRepository.save(fine);

        assertEquals(100.0, updated.getAmount());
        assertEquals("UNPAID", updated.getStatus());
    }

    // Test 4: Delete a fine
    @Test
    void testDeleteFine() {

        Fine fine = fineRepository.save(
                new Fine(101L, 50.0, "UNPAID")
        );

        Long id = fine.getFineId();

        fineRepository.deleteById(id);

        assertFalse(
                fineRepository.findById(id).isPresent()
        );
    }

    // Test 5: Find fines using borrow ID
    @Test
    void testFindAllByBorrowId() {

        fineRepository.save(
                new Fine(101L, 50.0, "UNPAID")
        );

        fineRepository.save(
                new Fine(101L, 30.0, "UNPAID")
        );

        fineRepository.save(
                new Fine(102L, 0.0, "PAID")
        );

        List<Fine> results =
                fineRepository.findAllByBorrowId(101L);

        assertEquals(2, results.size());

        assertTrue(
                results.stream().allMatch(
                    fine -> fine.getBorrowId().equals(101L)
                )
        );
    }
}
