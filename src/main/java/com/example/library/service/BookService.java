package com.example.library.service;

import com.example.library.entity.Book;
import com.example.library.exception.BookNotFoundException;
import com.example.library.repository.BookRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<Book> getAllBooks() {
        log.debug("Entering getAllBooks method");
        List<Book> books = bookRepository.findAll();
        log.info("Successfully retrieved {} books", books.size());
        return books;
    }

    public Book getBookById(Long id) {
        log.debug("Entering getBookById method with id: {}", id);
        try {
            Book book = bookRepository.findById(id)
                    .orElseThrow(() -> new BookNotFoundException(id));
            log.info("Successfully retrieved book: {}", book);
            return book;
        } catch (BookNotFoundException e) {
            log.error("Error: Book not found with id: {}", id);
            throw e;
        }
    }

    public Book createBook(Book book) {
        log.debug("Entering createBook method with input book: {}", book);
        Book savedBook = bookRepository.save(book);
        log.info("Successfully created book: {}", savedBook);
        return savedBook;
    }

    public Book updateBook(Long id, Book book) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        existing.setTitle(book.getTitle());
        existing.setAuthor(book.getAuthor());
        existing.setCategory(book.getCategory());
        existing.setQuantity(book.getQuantity());
        return bookRepository.save(existing);
    }

    public Book patchBook(Long id, Book book) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        if (book.getTitle() != null) existing.setTitle(book.getTitle());
        if (book.getAuthor() != null) existing.setAuthor(book.getAuthor());
        if (book.getCategory() != null) existing.setCategory(book.getCategory());
        if (book.getQuantity() != null) existing.setQuantity(book.getQuantity());
        return bookRepository.save(existing);
    }

    public void deleteBook(Long id) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        bookRepository.delete(existing);
    }
}
