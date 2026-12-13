package edu.sumdu.persistence;

import jakarta.persistence.*;

@Entity
@Table(name = "books")
public class BookEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String title;
    String author;
    @Column(name = "pub_year")
    int year;
    @OneToMany(mappedBy = "book", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    java.util.List<CommentEntity> comments = new java.util.ArrayList<>();
}
