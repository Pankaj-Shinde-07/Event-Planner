package com.eventplanner.controller;

import com.eventplanner.dto.ContactForm;
import com.eventplanner.entity.ContactInquiry;
import com.eventplanner.service.ContactInquiryService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/contact")
public class ContactController {

    private final ContactInquiryService contactInquiryService;

    public ContactController(ContactInquiryService contactInquiryService) {
        this.contactInquiryService = contactInquiryService;
    }

    @GetMapping
    public String contactPage(@RequestParam(required = false) String city,
                              @RequestParam(required = false) String topic,
                              Model model) {
        if (!model.containsAttribute("contactForm")) {
            ContactForm form = new ContactForm();
            if (city != null && !city.isBlank()) {
                form.setCity(city.trim());
            }
            if (topic != null && !topic.isBlank()) {
                form.setOccasionType(topic.trim());
            }
            model.addAttribute("contactForm", form);
        }
        return "contact";
    }

    @PostMapping
    public String submitInquiry(@Valid @ModelAttribute("contactForm") ContactForm contactForm,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "contact";
        }
        ContactInquiry saved = contactInquiryService.submitInquiry(contactForm);
        redirectAttributes.addFlashAttribute("contactSuccess", true);
        redirectAttributes.addFlashAttribute("inquiryRef", String.format("EP-%04d", saved.getId()));
        redirectAttributes.addFlashAttribute("submittedName", saved.getFullName());
        redirectAttributes.addFlashAttribute("submittedEmail", saved.getEmail());
        redirectAttributes.addFlashAttribute("submittedMethod", saved.getPreferredContactMethod());
        return "redirect:/contact";
    }
}
