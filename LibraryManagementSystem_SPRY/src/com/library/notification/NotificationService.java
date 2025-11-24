package com.library.notification;

import com.library.model.Wishlist;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NotificationService {
    private final Map<String, List<Wishlist>> wishlistMap;
    private final ExecutorService executorService;

    public NotificationService() {
        this.wishlistMap = new HashMap<>();
        this.executorService = Executors.newFixedThreadPool(5);
    }

    public void addToWishlist(String userId, String isbn) {
        Wishlist wishlist = new Wishlist(userId, isbn);
        wishlistMap.computeIfAbsent(isbn, k -> new ArrayList<>()).add(wishlist);
        System.out.println("Added to wishlist: User " + userId + " wishlisted book ISBN: " + isbn);
    }

    public boolean removeFromWishlist(String userId, String isbn) {
        List<Wishlist> wishlists = wishlistMap.get(isbn);
        if (wishlists != null) {
            boolean removed = wishlists.removeIf(w -> w.getUserId().equals(userId));
            if (wishlists.isEmpty()) {
                wishlistMap.remove(isbn);
            }
            return removed;
        }
        return false;
    }

    public List<String> getUsersWhoWishlistedBook(String isbn) {
        List<Wishlist> wishlists = wishlistMap.get(isbn);
        if (wishlists == null) {
            return new ArrayList<>();
        }
        return wishlists.stream()
                .map(Wishlist::getUserId)
                .distinct()
                .collect(java.util.stream.Collectors.toList());
    }

    public void notifyWishlistUsersAsync(String isbn, String bookTitle) {
        executorService.submit(() -> {
            try {
                notifyUsers(isbn, bookTitle);
            } catch (Exception e) {
                System.err.println("Error sending notifications for ISBN " + isbn + ": " + e.getMessage());
            }
        });
    }

    private void notifyUsers(String isbn, String bookTitle) {
        List<String> userIds = getUsersWhoWishlistedBook(isbn);

        if (userIds.isEmpty()) {
            System.out.println("No users to notify for book: " + bookTitle + " (ISBN: " + isbn + ")");
            return;
        }

        System.out.println("\n--- Starting Async Notification Process ---");
        System.out.println("Book returned: " + bookTitle + " (ISBN: " + isbn + ")");

        for (String userId : userIds) {
            try {
                Thread.sleep(100);
                System.out.println("Notification prepared for user_id: " + userId + " - Book [" + bookTitle + "] is now available.");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Notification interrupted for user: " + userId);
            }
        }

        System.out.println("--- Async Notification Process Complete ---\n");
    }

    public void shutdown() {
        executorService.shutdown();
    }

    public Map<String, List<Wishlist>> getAllWishlists() {
        return new HashMap<>(wishlistMap);
    }
}
