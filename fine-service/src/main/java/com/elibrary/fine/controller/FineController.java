package com.elibrary.fine.controller;

import com.elibrary.fine.entity.Fine;
import com.elibrary.fine.repository.FineRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@RestController
@RequestMapping("/fines")
public class FineController {

    private final FineRepository fineRepository;

    public FineController(FineRepository fineRepository) {
        this.fineRepository = fineRepository;
    }

    // Get all fine records
    @GetMapping
    public List<Fine> getAllFines() {
        return fineRepository.findAll();
    }

    // Get fine by ID
    @GetMapping("/{id}")
    public ResponseEntity<Fine> getFineById(@PathVariable Long id) {
        return fineRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Create a fine manually
    @PostMapping
    public ResponseEntity<?> createFine(@RequestBody Fine fine) {

        if (fine.getBorrowId() == null
                || fine.getAmount() == null
                || fine.getStatus() == null) {
            return ResponseEntity.badRequest()
                    .body("borrowId, amount and status are required");
        }

        List<Fine> existingFines =
                fineRepository.findAllByBorrowId(fine.getBorrowId());

        if (!existingFines.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("A fine already exists for this borrow ID");
        }

        return ResponseEntity.ok(fineRepository.save(fine));
    }

    // Calculate fine for a returned book
    @PostMapping("/calculate")
    public ResponseEntity<?> calculateFine(
            @RequestBody FineRequest request) {

        // Validate request
        if (request.borrowId() == null
                || request.issueDate() == null
                || request.returnDate() == null) {
            return ResponseEntity.badRequest()
                    .body("borrowId, issueDate and returnDate are required");
        }

        if (request.returnDate().isBefore(request.issueDate())) {
            return ResponseEntity.badRequest()
                    .body("returnDate cannot be before issueDate");
        }

        // Calculate the fine: seven-day borrowing period, ₹10 per late day
        LocalDate dueDate = request.issueDate().plusDays(7);

        long lateDays = 0;

        if (request.returnDate().isAfter(dueDate)) {
            lateDays = ChronoUnit.DAYS.between(
                    dueDate,
                    request.returnDate()
            );
        }

        double amount = lateDays * 10.0;
        String status = amount > 0 ? "UNPAID" : "PAID";

        // Find an existing fine for this borrow
        List<Fine> existingFines =
                fineRepository.findAllByBorrowId(request.borrowId());

        if (!existingFines.isEmpty()) {

            // Recalculate and update the existing record
            Fine existingFine = existingFines.get(0);

            existingFine.setAmount(amount);
            existingFine.setStatus(status);

            return ResponseEntity.ok(
                    fineRepository.save(existingFine)
            );
        }

        // Create a fine only when none exists
        Fine fine = new Fine(
                request.borrowId(),
                amount,
                status
        );

        return ResponseEntity.ok(fineRepository.save(fine));
    }

    // Update a fine
    @PutMapping("/{id}")
    public ResponseEntity<Fine> updateFine(
            @PathVariable Long id,
            @RequestBody Fine updatedFine) {

        return fineRepository.findById(id)
                .map(fine -> {
                    fine.setBorrowId(updatedFine.getBorrowId());
                    fine.setAmount(updatedFine.getAmount());
                    fine.setStatus(updatedFine.getStatus());

                    Fine savedFine = fineRepository.save(fine);

                    return ResponseEntity.ok(savedFine);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Delete a fine
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFine(@PathVariable Long id) {

        if (!fineRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        fineRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    // Request received from Borrow Service
    private record FineRequest(
            Long borrowId,
            LocalDate issueDate,
            LocalDate returnDate
    ) {
    }
}
