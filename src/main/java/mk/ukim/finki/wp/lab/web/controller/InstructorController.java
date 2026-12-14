package mk.ukim.finki.wp.lab.web.controller;

import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.service.InstructorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class InstructorController {
    private final InstructorService instructorService;

    public InstructorController(InstructorService instructorService){
        this.instructorService = instructorService;
    }

    @GetMapping("/instructors")
    public String getWorkshopsPage(@RequestParam(required = false) String text,
                                   @RequestParam(required = false) String errorMessage,
                                   Model model) {

        String searchText = (text == null || text.isBlank()) ? null : text;

        List<Instructor> instructors = searchText == null? instructorService.findAll()
                : instructorService.findAllByNameStartingWithOrSurnameStartingWith(searchText, searchText);

        model.addAttribute("instructors", instructors);
        model.addAttribute("errorMessage", errorMessage);
        model.addAttribute("searchText", searchText);

        return "listInstructors";
    }
}
