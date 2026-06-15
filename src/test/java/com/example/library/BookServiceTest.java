package com.example.library;

import com.example.library.entity.Book;
import com.example.library.exception.BookNotFoundException;
import com.example.library.repository.BookRepository;
import com.example.library.service.BookService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void getAllBooks_returnList() {
        // 1. Tạo 2 Book giả
        Book book1 = new Book(1L, "Book One", "Author A", "Category X", 10);
        Book book2 = new Book(2L, "Book Two", "Author B", "Category Y", 5);
        List<Book> mockBooks = List.of(book1, book2);

        // 2. Mock: when(bookRepository.findAll()).thenReturn(...)
        when(bookRepository.findAll()).thenReturn(mockBooks);

        // 3. Gọi bookService.getAllBooks()
        List<Book> result = bookService.getAllBooks();

        // 4. Assert kết quả có 2 phần tử
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Book One", result.get(0).getTitle());
        assertEquals("Book Two", result.get(1).getTitle());
        verify(bookRepository, times(1)).findAll();
    }

    @Test
    void getBookById_found() {
        // 1. Tạo 1 Book giả với id = 1L
        Book mockBook = new Book(1L, "Book One", "Author A", "Category X", 10);

        // 2. Mock: when(bookRepository.findById(1L)).thenReturn(Optional.of(...))
        when(bookRepository.findById(1L)).thenReturn(Optional.of(mockBook));

        // 3. Gọi bookService.getBookById(1L)
        Book result = bookService.getBookById(1L);

        // 4. Assert Book trả về đúng
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Book One", result.getTitle());
        verify(bookRepository, times(1)).findById(1L);
    }

    @Test
    void getBookById_notFound() {
        // 1. Mock: when(bookRepository.findById(99L)).thenReturn(Optional.empty())
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        // 2. Assert: assertThrows(BookNotFoundException.class, ...)
        assertThrows(BookNotFoundException.class, () -> {
            bookService.getBookById(99L);
        });
        verify(bookRepository, times(1)).findById(99L);
    }
}
