package com.library.model;

import java.util.Objects;

public class Wishlist {
    private String userId;
    private String isbn;

    public Wishlist(String userId, String isbn) {
        this.userId = userId;
        this.isbn = isbn;
    }

    public String getUserId() {
        return userId;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Wishlist wishlist = (Wishlist) o;
        return Objects.equals(userId, wishlist.userId) && Objects.equals(isbn, wishlist.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, isbn);
    }

    @Override
    public String toString() {
        return "Wishlist{" +
                "userId='" + userId + '\'' +
                ", isbn='" + isbn + '\'' +
                '}';
    }
}
