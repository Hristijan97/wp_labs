package mk.ukim.finki.wp.lab.service.impl;

import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class WorkshopServiceImpl implements WorkshopService {

    private final WorkshopRepository workshopRepository;
    private final InstructorRepository instructorRepository;

    public WorkshopServiceImpl(WorkshopRepository workshopRepository,
                               InstructorRepository instructorRepository) {
        this.workshopRepository = workshopRepository;
        this.instructorRepository = instructorRepository;
    }

    @Override
    public List<Workshop> listAll() {
        return workshopRepository.findAll();
    }

    @Override
    public List<Workshop> search(String text, Double maxPrice) {
        return workshopRepository.findAll().stream()
                .filter(w -> text == null || text.isBlank()
                        || w.getTitle().toLowerCase().contains(text.toLowerCase())
                        || w.getCategory().toLowerCase().contains(text.toLowerCase()))
                .filter(w -> maxPrice == null || w.getPrice() <= maxPrice)
                .toList();
    }

    @Override
    public List<Workshop> findAllByInstructor(Long instructorId) {
        return workshopRepository.findAllByInstructor_Id(instructorId);
    }

    @Override
    public Optional<Workshop> findById(Long id) {
        return workshopRepository.findById(id);
    }

    @Override
    public Workshop create(String title, String category, Double price, Integer capacity, Long instructorId) {
        validateInputs(title, category, price, capacity);

        Instructor instructor = instructorRepository.findById(instructorId)
                .orElseThrow(() -> new IllegalArgumentException("Instructor not found"));

        Workshop workshop = new Workshop(title, category, price, capacity, instructor);
        return workshopRepository.save(workshop);
    }

    @Override
    public Workshop update(Long id, String title, String category, Double price, Integer capacity, Integer rating, Long instructorId) {
        validateInputs(title, category, price, capacity);

        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workshop not found"));

        Instructor instructor = instructorRepository.findById(instructorId)
                .orElseThrow(() -> new IllegalArgumentException("Instructor not found"));

        workshop.setTitle(title);
        workshop.setCategory(category);
        workshop.setPrice(price);
        workshop.setCapacity(capacity);

        if (rating != null) {
            List<Integer> oldRatings = workshop.getRatings();
            oldRatings.add(rating);
            workshop.setRatings(oldRatings);

            double avg = oldRatings.stream()
                    .mapToInt(Integer::intValue)
                    .average()
                    .orElse(0.0);

            workshop.setAverageRating(avg);
        }

        workshop.setInstructor(instructor);

        return workshopRepository.save(workshop);
    }

    @Override
    public void deleteById(Long id) {
        workshopRepository.deleteById(id);
    }

    @Override
    public boolean canEdit(Long workshopId, String username, boolean isAdmin) {
        if (isAdmin) {
            return true;
        }
        if (username == null) {
            return false;
        }
        return workshopRepository.findById(workshopId)
                .map(w -> w.getInstructor() != null
                        && username.equals(w.getInstructor().getUsername()))
                .orElse(false);
    }

    @Override
    public List<Workshop> findAllByInstructorUsername(String username) {
        return workshopRepository.findAllByInstructor_Username(username);
    }

    // za servletot
    @Override
    @Transactional
    public void deleteByTitle(String title) {
        workshopRepository.deleteByTitle(title);
    }

    @Override
    public double calculateAverageRating(Long id) {
        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workshop not found"));

        return workshop.getRatings().stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);
    }

    private void validateInputs(String title, String category, Double price, Integer capacity) {
        if (title == null || title.isBlank()
                || category == null || category.isBlank()
                || price == null || price < 0
                || capacity == null || capacity < 0) {
            throw new IllegalArgumentException("Invalid workshop parameters");
        }
    }
}