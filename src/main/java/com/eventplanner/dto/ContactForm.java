package com.eventplanner.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class ContactForm {

    @NotBlank(message = "Please enter your full name.")
    @Size(max = 120, message = "Name must be 120 characters or fewer.")
    private String fullName;

    @NotBlank(message = "Please enter your email address.")
    @Email(message = "Enter a valid email address.")
    @Size(max = 150, message = "Email must be 150 characters or fewer.")
    private String email;

    @NotBlank(message = "Please enter a phone or WhatsApp number.")
    @Pattern(regexp = "^[+]?[0-9\\s()-]{7,20}$", message = "Enter a valid phone number.")
    private String phone;

    @NotBlank(message = "Select your celebration city.")
    private String city = "Pune";

    @NotBlank(message = "Choose an occasion or inquiry topic.")
    private String occasionType;

    private LocalDate eventDate;

    @NotBlank(message = "Choose how you would like us to reach you.")
    private String preferredContactMethod = "WhatsApp";

    @NotBlank(message = "Add a short subject for your inquiry.")
    @Size(max = 150, message = "Subject must be 150 characters or fewer.")
    private String subject;

    @NotBlank(message = "Tell us a little about your event or question.")
    @Size(min = 10, max = 2000, message = "Please share between 10 and 2000 characters.")
    private String message;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getOccasionType() { return occasionType; }
    public void setOccasionType(String occasionType) { this.occasionType = occasionType; }
    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }
    public String getPreferredContactMethod() { return preferredContactMethod; }
    public void setPreferredContactMethod(String preferredContactMethod) { this.preferredContactMethod = preferredContactMethod; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
