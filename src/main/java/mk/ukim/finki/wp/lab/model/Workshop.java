package mk.ukim.finki.wp.lab.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Workshop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String category;
    private double price;
    private int capacity;

    @ManyToOne
    private Instructor instructor;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<Integer> ratings;

    private double averageRating;

    public Workshop(String title, String category, double price, int capacity, Instructor instructor) {
        this.title = title;
        this.category = category;
        this.price = price;
        this.capacity = capacity;
        this.instructor = instructor;
        this.ratings = new ArrayList<>();
        this.averageRating = 0.0;
    }
}