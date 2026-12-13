package edu.sumdu.persistence;

import jakarta.persistence.*;

@Entity
@Table(name = "comments")
public class CommentEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    BookEntity book;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    UserEntity user;
    String body;
    java.time.Instant createdAt;
}
