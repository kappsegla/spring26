package org.example.spring26;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class EventPageController {

    private final EventService eventService;

    public EventPageController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) Long referenceId, Model model) {
        model.addAttribute("events", eventService.findAllForPage(referenceId));
        model.addAttribute("referenceId", referenceId);
        model.addAttribute("eventForm", new EventRequest(null, null, null));
        return "events";
    }

    @PostMapping("/events")
    public String create(@Valid @ModelAttribute("eventForm") EventRequest request,
                         BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("events", eventService.findAllForPage(null));
            model.addAttribute("referenceId", null);
            return "events";
        }

        eventService.create(request);
        return "redirect:/";
    }
}