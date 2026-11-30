package mk.ukim.finki.wp.lab.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Workshop {
    private Long id;
    private String title;
    private String category;
    private double price;
    private int capacity;
    private Instructor instructor;
    private List<Integer> ratings;
    private double averageRating;

    public Workshop(String title, String category, double price, int capacity, Instructor instructor) {
        this.id = (long) (Math.random() * 1000);
        this.title = title;
        this.category = category;
        this.price = price;
        this.capacity = capacity;
        this.instructor = instructor;
        this.ratings = new ArrayList<>();
        this.averageRating = 0.0;
    }
}