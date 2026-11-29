
package com.elibrary.book.repository;

import com.elibrary.book.entity.Book;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;


    // TEST 1: Save and retrieve a book
    @Test
    void testSaveAndFindBook() {

        Book book = new Book(
            "Java Programming",
            "James",
            10,
            8
        );

        Book savedBook = bookRepository.saveAndFlush(book);

        assertNotNull(savedBook.getBookId());

        Optional<Book> result =
            bookRepository.findById(savedBook.getBookId());

        assertTrue(result.isPresent());

        assertEquals(
            "Java Programming",
            result.get().getTitle()
        );
    }


    // TEST 2: Update a book
    @Test
    void testUpdateBook() {

        Book book = new Book(
            "Python",
            "John",
            5,
            3
        );

        Book savedBook = bookRepository.saveAndFlush(book);

        savedBook.setTitle("Advanced Python");
        savedBook.setTotalCopies(10);

        bookRepository.saveAndFlush(savedBook);

        Optional<Book> result =
            bookRepository.findById(savedBook.getBookId());

        assertTrue(result.isPresent());

        assertEquals(
            "Advanced Python",
            result.get().getTitle()
        );

        assertEquals(
            10,
            result.get().getTotalCopies()
        );
    }


    // TEST 3: Delete a book
    @Test
    void testDeleteBook() {

        Book book = new Book(
            "C Programming",
            "Dennis",
            8,
            6
        );

        Book savedBook = bookRepository.saveAndFlush(book);

        Long bookId = savedBook.getBookId();

        bookRepository.deleteById(bookId);

        bookRepository.flush();

        Optional<Book> result =
            bookRepository.findById(bookId);

        assertFalse(result.isPresent());
    }


    // TEST 4: Find all books
    @Test
    void testFindAllBooks() {

        Book book1 = new Book(
            "Java",
            "James",
            10,
            8
        );

        Book book2 = new Book(
            "Python",
            "John",
            5,
            3
        );

        bookRepository.saveAndFlush(book1);
        bookRepository.saveAndFlush(book2);

        assertTrue(bookRepository.count() >= 2);
    }

}
