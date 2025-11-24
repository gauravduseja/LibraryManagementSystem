import com.library.model.Book;
import com.library.model.Book.AvailabilityStatus;
import com.library.notification.NotificationService;
import com.library.service.BookService;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        NotificationService notificationService = new NotificationService();
        BookService bookService = new BookService(notificationService);

        System.out.println("=== Library Management System ===\n");

        System.out.println("--- CREATE Operations ---");

        try {
            Book book1 = bookService.createBook(
                "The Great Gatsby",
                "F. Scott Fitzgerald",
                "978-0-7432-7356-5",
                1925,
                AvailabilityStatus.AVAILABLE
            );
            System.out.println("Created: " + book1);

            Book book2 = bookService.createBook(
                "To Kill a Mockingbird",
                "Harper Lee",
                "978-0-06-112008-4",
                1960,
                AvailabilityStatus.BORROWED
            );
            System.out.println("Created: " + book2);

            Book book3 = bookService.createBook(
                "1984",
                "George Orwell",
                "978-0-452-28423-4",
                1949,
                AvailabilityStatus.AVAILABLE
            );
            System.out.println("Created: " + book3);

            Book book4 = bookService.createBook(
                "Animal Farm",
                "George Orwell",
                "978-0-452-28424-1",
                1945,
                AvailabilityStatus.BORROWED
            );
            System.out.println("Created: " + book4);

            Book book5 = bookService.createBook(
                "Pride and Prejudice",
                "Jane Austen",
                "978-0-14-143951-8",
                1813,
                AvailabilityStatus.AVAILABLE
            );
            System.out.println("Created: " + book5);

            try {
                bookService.createBook(
                    "Duplicate Book",
                    "Some Author",
                    "978-0-7432-7356-5",
                    2000,
                    AvailabilityStatus.AVAILABLE
                );
            } catch (IllegalArgumentException e) {
                System.out.println("Validation test - " + e.getMessage());
            }

            try {
                bookService.createBook(
                    "Future Book",
                    "Time Traveler",
                    "978-1-2345-6789-0",
                    2030,
                    AvailabilityStatus.AVAILABLE
                );
            } catch (IllegalArgumentException e) {
                System.out.println("Validation test - " + e.getMessage());
            }

        } catch (Exception e) {
            System.err.println("Error creating books: " + e.getMessage());
        }

        System.out.println();

        System.out.println("--- READ Operations ---");

        try {
            Book book = bookService.getBook("978-0-452-28423-4");
            System.out.println("Read single book: " + book);
        } catch (Exception e) {
            System.err.println("Error reading book: " + e.getMessage());
        }

        System.out.println("\nAll books:");
        List<Book> allBooks = bookService.getAllBooks();
        allBooks.forEach(System.out::println);

        System.out.println("\nPaginated read (page 0, size 2):");
        List<Book> page1 = bookService.getBooks(0, 2, null, null);
        page1.forEach(System.out::println);

        System.out.println("\nFiltered by author (George Orwell):");
        List<Book> orwellBooks = bookService.getBooks(0, 10, "George Orwell", null);
        orwellBooks.forEach(System.out::println);

        System.out.println("\nFiltered by published year (1949):");
        List<Book> books1949 = bookService.getBooks(0, 10, null, 1949);
        books1949.forEach(System.out::println);

        System.out.println();

        System.out.println("--- SEARCH Operations ---");

        System.out.println("Search for 'great':");
        List<Book> searchResults1 = bookService.searchBooks("great");
        searchResults1.forEach(System.out::println);

        System.out.println("\nSearch for 'orwell':");
        List<Book> searchResults2 = bookService.searchBooks("orwell");
        searchResults2.forEach(System.out::println);

        System.out.println("\nSearch for 'kill':");
        List<Book> searchResults3 = bookService.searchBooks("kill");
        searchResults3.forEach(System.out::println);

        System.out.println();

        System.out.println("--- WISHLIST Setup ---");

        notificationService.addToWishlist("user_101", "978-0-06-112008-4");
        notificationService.addToWishlist("user_102", "978-0-06-112008-4");
        notificationService.addToWishlist("user_103", "978-0-06-112008-4");

        notificationService.addToWishlist("user_201", "978-0-452-28424-1");
        notificationService.addToWishlist("user_202", "978-0-452-28424-1");

        System.out.println();

        System.out.println("--- UPDATE Operations ---");

        try {
            Book updated1 = bookService.updateBook(
                "978-0-7432-7356-5",
                "The Great Gatsby - Special Edition",
                null,
                null,
                null
            );
            System.out.println("Updated: " + updated1);
        } catch (Exception e) {
            System.err.println("Error updating book: " + e.getMessage());
        }

        System.out.println("\nUpdating 'To Kill a Mockingbird' from BORROWED to AVAILABLE...");
        try {
            Book updated2 = bookService.updateBook(
                "978-0-06-112008-4",
                null,
                null,
                null,
                AvailabilityStatus.AVAILABLE
            );
            System.out.println("Updated: " + updated2);
            System.out.println("API Response returned immediately! (Notifications processing in background)");
        } catch (Exception e) {
            System.err.println("Error updating book: " + e.getMessage());
        }

        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\nUpdating 'Animal Farm' from BORROWED to AVAILABLE...");
        try {
            Book updated3 = bookService.updateBook(
                "978-0-452-28424-1",
                null,
                null,
                null,
                AvailabilityStatus.AVAILABLE
            );
            System.out.println("Updated: " + updated3);
            System.out.println("API Response returned immediately! (Notifications processing in background)");
        } catch (Exception e) {
            System.err.println("Error updating book: " + e.getMessage());
        }

        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println();

        System.out.println("--- DELETE Operations ---");

        boolean deleted = bookService.deleteBook("978-0-14-143951-8");
        System.out.println("Deleted 'Pride and Prejudice': " + deleted);

        boolean deletedNonExistent = bookService.deleteBook("978-9-9999-9999-9");
        System.out.println("Deleted non-existent book: " + deletedNonExistent);

        System.out.println("\nRemaining books count: " + bookService.getTotalBookCount());
        System.out.println("Remaining books:");
        bookService.getAllBooks().forEach(System.out::println);

        System.out.println();

        System.out.println("--- Final Summary ---");
        System.out.println("Total books in inventory: " + bookService.getTotalBookCount());
        System.out.println("Available books: " + bookService.getAllBooks().stream()
            .filter(b -> b.getAvailabilityStatus() == AvailabilityStatus.AVAILABLE)
            .count());
        System.out.println("Borrowed books: " + bookService.getAllBooks().stream()
            .filter(b -> b.getAvailabilityStatus() == AvailabilityStatus.BORROWED)
            .count());

        notificationService.shutdown();
        System.out.println("\nLibrary Management System shutdown complete.");
    }
}