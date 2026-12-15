package mk.ukim.finki.wp.lab.bootstrap;

import jakarta.annotation.PostConstruct;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataHolder {

    private final WorkshopRepository workshopRepository;
    private final InstructorRepository instructorRepository;

    public DataHolder(WorkshopRepository workshopRepository, InstructorRepository instructorRepository) {
        this.workshopRepository = workshopRepository;
        this.instructorRepository = instructorRepository;
    }

    @PostConstruct
    public void init() {
        if (instructorRepository.count() == 0) {
            Instructor inst1 = new Instructor("Linus", "Torvalds", "linus.torvalds", "linus@example.com", "Linux & Open Source");
            Instructor inst2 = new Instructor("Ada", "Lovelace", "ada.lovelace", "ada@example.com", "Algorithms & Programming");
            Instructor inst3 = new Instructor("Grace", "Hopper", "grace.hopper", "grace@example.com", "Compilers & Systems");
            instructorRepository.saveAll(List.of(inst1,inst2,inst3));
        }

        if (workshopRepository.count() == 0) {
            List<Instructor> instructors = instructorRepository.findAll();
            Instructor inst1 = instructors.get(0);
            Instructor inst2 = instructors.get(1);
            Instructor inst3 = instructors.get(2);

            List<Workshop> workshops = List.of(
                new Workshop("Spring Boot Basics", "Backend", 1500.0, 15, inst2),
                new Workshop("Advanced React & Redux", "Frontend", 1800.0, 20, inst2),
                new Workshop("Docker and Kubernetes in Practice", "DevOps", 2200.0, 10, inst3),
                new Workshop("Machine Learning with Python", "AI", 2500.0, 0, inst1),     // capacity 0
                new Workshop("Relational Database Optimization", "Database", 1200.0, 12, inst2),
                new Workshop("Full-Stack TypeScript", "Web", 1700.0, 8, inst2),
                new Workshop("Linux System Administration", "DevOps", 1400.0, 0, inst3),  // capacity 0
                new Workshop("REST API Security and OAuth2", "Security", 2100.0, 5, inst2),
                new Workshop("UI/UX Design for Developers", "Design", 2300.0, 18, inst1),
                new Workshop("Introduction to Cloud Computing", "Cloud", 2000.0, 14, inst3)
            );
            workshopRepository.saveAll(workshops);
        }
    }
}