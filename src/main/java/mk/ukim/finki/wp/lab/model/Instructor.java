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

    @Column(unique = true)
    private String username;
    private String email;
    private String expertise;

    @OneToMany(mappedBy = "instructor")
    private List<Workshop> workshops;

    public Instructor(String name, String surname, String username, String email, String expertise) {
        this.name = name;
        this.surname = surname;
        this.username = username;
        this.email = email;
        this.expertise = expertise;
        this.workshops = new ArrayList<>();
    }
}