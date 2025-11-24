package com.library.service;

import com.library.model.Book;
import com.library.model.Book.AvailabilityStatus;
import com.library.notification.NotificationService;

import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;

public class BookService {
    private final Map<String, Book> bookInventory;
    private final NotificationService notificationService;

    public BookService(NotificationService notificationService) {
        this.bookInventory = new HashMap<>();
        this.notificationService = notificationService;
    }

    public Book createBook(String title, String author, String isbn, int publishedYear, AvailabilityStatus status) {
        if (bookInventory.containsKey(isbn)) {
            throw new IllegalArgumentException("Book with ISBN " + isbn + " already exists");
        }

        if (!isValidYear(publishedYear)) {
            throw new IllegalArgumentException("Invalid published year: " + publishedYear);
        }

        Book book = new Book(title, author, isbn, publishedYear, status);
        bookInventory.put(isbn, book);
        return book;
    }

    public Book getBook(String isbn) {
        Book book = bookInventory.get(isbn);
        if (book == null) {
            throw new NoSuchElementException("Book with ISBN " + isbn + " not found");
        }
        return book;
    }

    public List<Book> getAllBooks() {
        return new ArrayList<>(bookInventory.values());
    }

    public List<Book> getBooks(int page, int pageSize, String filterAuthor, Integer filterPublishedYear) {
        List<Book> allBooks = new ArrayList<>(bookInventory.values());

        if (filterAuthor != null && !filterAuthor.isEmpty()) {
            allBooks = allBooks.stream()
                    .filter(book -> book.getAuthor().equalsIgnoreCase(filterAuthor))
                    .collect(Collectors.toList());
        }

        if (filterPublishedYear != null) {
            allBooks = allBooks.stream()
                    .filter(book -> book.getPublishedYear() == filterPublishedYear)
                    .collect(Collectors.toList());
        }

        int start = page * pageSize;
        int end = Math.min(start + pageSize, allBooks.size());

        if (start >= allBooks.size()) {
            return new ArrayList<>();
        }

        return allBooks.subList(start, end);
    }

    public Book updateBook(String isbn, String title, String author, Integer publishedYear, AvailabilityStatus status) {
        Book book = bookInventory.get(isbn);
        if (book == null) {
            throw new NoSuchElementException("Book with ISBN " + isbn + " not found");
        }

        AvailabilityStatus oldStatus = book.getAvailabilityStatus();

        if (title != null) {
            book.setTitle(title);
        }
        if (author != null) {
            book.setAuthor(author);
        }
        if (publishedYear != null) {
            if (!isValidYear(publishedYear)) {
                throw new IllegalArgumentException("Invalid published year: " + publishedYear);
            }
            book.setPublishedYear(publishedYear);
        }
        if (status != null) {
            book.setAvailabilityStatus(status);
        }

        if (oldStatus == AvailabilityStatus.BORROWED &&
            book.getAvailabilityStatus() == AvailabilityStatus.AVAILABLE) {
            notificationService.notifyWishlistUsersAsync(isbn, book.getTitle());
        }

        return book;
    }

    public boolean deleteBook(String isbn) {
        Book removed = bookInventory.remove(isbn);
        return removed != null;
    }

    public List<Book> searchBooks(String query) {
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String lowerQuery = query.toLowerCase();
        return bookInventory.values().stream()
                .filter(book ->
                    book.getTitle().toLowerCase().contains(lowerQuery) ||
                    book.getAuthor().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
    }

    private boolean isValidYear(int year) {
        int currentYear = Year.now().getValue();
        return year >= 1000 && year <= currentYear;
    }

    public int getTotalBookCount() {
        return bookInventory.size();
    }
}
