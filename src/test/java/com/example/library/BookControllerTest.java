package com.example.library;

import com.example.library.controller.BookController;
import com.example.library.entity.Book;
import com.example.library.exception.BookNotFoundException;
import com.example.library.exception.GlobalExceptionHandler;
import com.example.library.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {BookController.class, GlobalExceptionHandler.class})
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAll_shouldReturn200AndList() throws Exception {
        // 1. Mock bookService.getAllBooks() trả về 1 list có sách
        Book book1 = new Book(1L, "Book One", "Author A", "Category X", 10);
        Book book2 = new Book(2L, "Book Two", "Author B", "Category Y", 5);
        when(bookService.getAllBooks()).thenReturn(List.of(book1, book2));

        // 2. mockMvc.perform(get("/api/books"))
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Book One"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].title").value("Book Two"));

        verify(bookService, times(1)).getAllBooks();
    }

    @Test
    void getById_found_shouldReturn200() throws Exception {
        // 1. Mock bookService.getBookById(1L) trả về 1 Book
        Book book = new Book(1L, "Book One", "Author A", "Category X", 10);
        when(bookService.getBookById(1L)).thenReturn(book);

        // 2. mockMvc.perform(get("/api/books/1"))
        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Book One"))
                .andExpect(jsonPath("$.author").value("Author A"));

        verify(bookService, times(1)).getBookById(1L);
    }

    @Test
    void getById_notFound_shouldReturn404() throws Exception {
        // 1. Mock bookService.getBookById(99L) ném BookNotFoundException
        when(bookService.getBookById(99L)).thenThrow(new BookNotFoundException(99L));

        // 2. mockMvc.perform(get("/api/books/99"))
        mockMvc.perform(get("/api/books/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Book not found with id: 99"));

        verify(bookService, times(1)).getBookById(99L);
    }
}
