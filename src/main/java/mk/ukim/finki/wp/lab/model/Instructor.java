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
public class Instructor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String surname;
    private String email;
    private String expertise;

    @OneToMany(mappedBy = "instructor")
    private List<Workshop> workshops;

    public Instructor(String name, String surname, String email, String expertise) {
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.expertise = expertise;
        this.workshops = new ArrayList<>();
    }
}