package com.elibrary.borrow.controller;

import com.elibrary.borrow.entity.Borrow;
import com.elibrary.borrow.repository.BorrowRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/borrows")
public class BorrowController {

    private final BorrowRepository borrowRepository;
    private final RestTemplate restTemplate;

    public BorrowController(
            BorrowRepository borrowRepository,
            RestTemplate restTemplate) {

        this.borrowRepository = borrowRepository;
        this.restTemplate = restTemplate;
    }

    // Get all borrow records
    @GetMapping
    public List<Borrow> getAllBorrows() {
        return borrowRepository.findAll();
    }

    // Get borrow record by ID
    @GetMapping("/{id}")
    public ResponseEntity<Borrow> getBorrowById(
            @PathVariable Long id) {

        return borrowRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Borrow a book
    @PostMapping
    public ResponseEntity<?> createBorrow(
            @RequestBody Borrow borrow) {

        try {
            if (borrow.getUserId() == null
                    || borrow.getBookId() == null
                    || borrow.getIssueDate() == null) {

                return ResponseEntity.badRequest()
                        .body("userId, bookId and issueDate are required");
            }

            if (borrow.getIssueDate().isAfter(LocalDate.now())) {
                return ResponseEntity.badRequest()
                        .body("Issue date cannot be in the future");
            }

            if (borrow.getReturnDate() != null) {
                return ResponseEntity.badRequest()
                        .body("A new borrow must have a null returnDate");
            }

            BookResponse book = restTemplate.getForObject(
                    "http://BOOK-SERVICE/books/{id}",
                    BookResponse.class,
                    borrow.getBookId()
            );

            if (book == null) {
                return ResponseEntity.badRequest()
                        .body("Book not found");
            }

            if (book.availableCopies() == null
                    || book.availableCopies() <= 0) {

                return ResponseEntity.badRequest()
                        .body("Book is not available");
            }

            BookUpdateRequest updateRequest =
                    new BookUpdateRequest(
                            book.title(),
                            book.author(),
                            book.totalCopies(),
                            book.availableCopies() - 1
                    );

            restTemplate.put(
                    "http://BOOK-SERVICE/books/{id}",
                    updateRequest,
                    borrow.getBookId()
            );

            Borrow savedBorrow = borrowRepository.save(borrow);

            return ResponseEntity.ok(savedBorrow);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Unable to process borrow: "
                            + e.getMessage());
        }
    }

    // Return a book and calculate fine
    @PutMapping("/{id}")
    public ResponseEntity<?> updateBorrow(
            @PathVariable Long id,
            @RequestBody Borrow updatedBorrow) {

        try {
            Borrow borrow = borrowRepository.findById(id)
                    .orElse(null);

            if (borrow == null) {
                return ResponseEntity.notFound().build();
            }

            // Prevent returning the same borrow twice
            if (borrow.getReturnDate() != null) {
                return ResponseEntity.badRequest()
                        .body("This book has already been returned");
            }

            LocalDate returnDate = updatedBorrow.getReturnDate();

            if (returnDate == null) {
                return ResponseEntity.badRequest()
                        .body("returnDate is required");
            }

            if (returnDate.isBefore(borrow.getIssueDate())) {
                return ResponseEntity.badRequest()
                        .body("returnDate cannot be before issueDate");
            }

            BookResponse book = restTemplate.getForObject(
                    "http://BOOK-SERVICE/books/{id}",
                    BookResponse.class,
                    borrow.getBookId()
            );

            if (book == null) {
                return ResponseEntity.badRequest()
                        .body("Book not found");
            }

            if (book.availableCopies() == null
                    || book.totalCopies() == null
                    || book.availableCopies() >= book.totalCopies()) {

                return ResponseEntity.badRequest()
                        .body("Book stock cannot be increased further");
            }

            // Increase available copies only for a valid first return
            BookUpdateRequest updateRequest =
                    new BookUpdateRequest(
                            book.title(),
                            book.author(),
                            book.totalCopies(),
                            book.availableCopies() + 1
                    );

            restTemplate.put(
                    "http://BOOK-SERVICE/books/{id}",
                    updateRequest,
                    borrow.getBookId()
            );

            // Preserve userId, bookId and issueDate
            borrow.setReturnDate(returnDate);

            Borrow savedBorrow = borrowRepository.save(borrow);

            FineRequest fineRequest = new FineRequest(
                    savedBorrow.getBorrowId(),
                    savedBorrow.getIssueDate(),
                    savedBorrow.getReturnDate()
            );

            FineResponse fineResponse = restTemplate.postForObject(
                    "http://FINE-SERVICE/fines/calculate",
                    fineRequest,
                    FineResponse.class
            );

            return ResponseEntity.ok(
                    new ReturnResponse(savedBorrow, fineResponse)
            );

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Unable to process return: "
                            + e.getMessage());
        }
    }

    // Delete borrow record
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBorrow(
            @PathVariable Long id) {

        if (!borrowRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        borrowRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    private record BookResponse(
            Long bookId,
            String title,
            String author,
            Integer totalCopies,
            Integer availableCopies) {
    }

    private record BookUpdateRequest(
            String title,
            String author,
            Integer totalCopies,
            Integer availableCopies) {
    }

    private record FineRequest(
            Long borrowId,
            LocalDate issueDate,
            LocalDate returnDate) {
    }

    private record FineResponse(
            Long fineId,
            Long borrowId,
            Double amount,
            String status) {
    }

    private record ReturnResponse(
            Borrow borrow,
            FineResponse fine) {
    }
}
