package mk.ukim.finki.wp.lab.service;

import mk.ukim.finki.wp.lab.model.Workshop;
import java.util.List;
import java.util.Optional;

public interface WorkshopService {
    List<Workshop> listAll();
    List<Workshop> search(String text, Double maxPrice);
    List<Workshop> findAllByInstructor(Long instructorId);
    Optional<Workshop> findById(Long id);
    Workshop create(String title, String category, Double price, Integer capacity, Long instructorId);
    Workshop update(Long id, String title, String category, Double price, Integer capacity, Integer rating, Long instructorId);
    void deleteById(Long id);

    boolean canEdit(Long workshopId, String username, boolean isAdmin);
    List<Workshop> findAllByInstructorUsername(String username);

    // za servletot
    void deleteByTitle(String title);

    double calculateAverageRating(Long id);
}