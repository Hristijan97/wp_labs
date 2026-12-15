package mk.ukim.finki.wp.lab.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/my-workshops")
public class InstructorDashboardController {

    private final WorkshopService workshopService;
    private final RegistrationService registrationService;

    public InstructorDashboardController(WorkshopService workshopService,
                                         RegistrationService registrationService) {
        this.workshopService = workshopService;
        this.registrationService = registrationService;
    }

    @GetMapping
    public String getMyWorkshops(HttpServletRequest request, Model model) {
        String username = request.getRemoteUser();
        List<Workshop> workshops = workshopService.findAllByInstructorUsername(username);

        Map<Long, Integer> registrationCounts = new HashMap<>();
        Map<Long, Integer> reservedSeatsCounts = new HashMap<>();

        for (Workshop w : workshops) {
            List<Registration> regs = registrationService.findAllByWorkshopId(w.getId());
            registrationCounts.put(w.getId(), regs.size());
            int totalSeats = regs.stream().mapToInt(Registration::getNumberOfSeats).sum();
            reservedSeatsCounts.put(w.getId(), totalSeats);
        }

        model.addAttribute("workshops", workshops);
        model.addAttribute("registrationCounts", registrationCounts);
        model.addAttribute("reservedSeatsCounts", reservedSeatsCounts);
        return "myWorkshops";
    }

    @GetMapping("/{id}/participants")
    public String getWorkshopParticipants(@PathVariable Long id,
                                          HttpServletRequest request,
                                          Model model) {
        if (!workshopService.canEdit(id, request.getRemoteUser(), false)) {
            throw new AccessDeniedException("You are not allowed to view participants for this workshop");
        }

        Workshop workshop = workshopService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workshop not found"));
        List<Registration> participants = registrationService.findAllByWorkshopId(id);

        model.addAttribute("workshop", workshop);
        model.addAttribute("participants", participants);
        return "workshopParticipants";
    }
}