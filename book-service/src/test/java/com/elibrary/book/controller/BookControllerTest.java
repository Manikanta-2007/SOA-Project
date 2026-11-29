
package com.elibrary.book.controller;

import com.elibrary.book.entity.Book;
import com.elibrary.book.repository.BookRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookControllerTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookController bookController;

    @Test
    void testGetAllBooks() {
        List<Book> books = Arrays.asList(
            new Book("Java Programming", "James", 10, 8),
            new Book("Python Programming", "John", 5, 3)
        );

        when(bookRepository.findAll()).thenReturn(books);

        List<Book> result = bookController.getAllBooks();

        assertEquals(2, result.size());
        assertEquals("Java Programming", result.get(0).getTitle());

        verify(bookRepository).findAll();
    }

    @Test
    void testGetBookById() {
        Book book = new Book("Java Programming", "James", 10, 8);

        when(bookRepository.findById(1L))
            .thenReturn(Optional.of(book));

        ResponseEntity<Book> response =
            bookController.getBookById(1L);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Java Programming", response.getBody().getTitle());
    }

    @Test
    void testGetBookByIdNotFound() {
        when(bookRepository.findById(100L))
            .thenReturn(Optional.empty());

        ResponseEntity<Book> response =
            bookController.getBookById(100L);

        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    void testAddBook() {
        Book book = new Book("Spring Boot", "Robert", 10, null);

        when(bookRepository.save(any(Book.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Book result = bookController.addBook(book);

        assertNotNull(result);
        assertEquals("Spring Boot", result.getTitle());
        assertEquals(10, result.getAvailableCopies());

        verify(bookRepository).save(book);
    }

    @Test
    void testUpdateBook() {
        Book existingBook =
            new Book("Java", "James", 10, 8);

        Book updatedBook =
            new Book("Advanced Java", "James", 15, 12);

        when(bookRepository.findById(1L))
            .thenReturn(Optional.of(existingBook));

        when(bookRepository.save(any(Book.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<Book> response =
            bookController.updateBook(1L, updatedBook);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Advanced Java", response.getBody().getTitle());
        assertEquals(15, response.getBody().getTotalCopies());

        verify(bookRepository).save(existingBook);
    }

    @Test
    void testUpdateBookNotFound() {
        Book updatedBook =
            new Book("Advanced Java", "James", 15, 12);

        when(bookRepository.findById(100L))
            .thenReturn(Optional.empty());

        ResponseEntity<Book> response =
            bookController.updateBook(100L, updatedBook);

        assertEquals(404, response.getStatusCode().value());

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void testDeleteBook() {
        when(bookRepository.existsById(1L)).thenReturn(true);

        ResponseEntity<Void> response =
            bookController.deleteBook(1L);

        assertEquals(204, response.getStatusCode().value());

        verify(bookRepository).deleteById(1L);
    }

    @Test
    void testDeleteBookNotFound() {
        when(bookRepository.existsById(100L)).thenReturn(false);

        ResponseEntity<Void> response =
            bookController.deleteBook(100L);

        assertEquals(404, response.getStatusCode().value());

        verify(bookRepository, never()).deleteById(100L);
    }
}
