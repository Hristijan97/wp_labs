package mk.ukim.finki.wp.lab.repository;

import mk.ukim.finki.wp.lab.model.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration,Long> {
    void deleteByWorkshop_Title(String title);
    List<Registration> findAllByUsername(String username);
    List<Registration> findAllByWorkshop_Id(Long workshopId);
    boolean existsByUsernameAndWorkshop_Id(String username, Long workshopId);
}