package edu.sumdu.core;

import java.time.Instant;
public record Comment(long id, long bookId, String author, String text, Instant createdAt,
                      long userId, String bookTitle) {}
