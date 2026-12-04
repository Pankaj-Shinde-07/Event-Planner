package com.eventplanner.service.impl;

import com.eventplanner.dto.ContactForm;
import com.eventplanner.entity.ContactInquiry;
import com.eventplanner.repository.ContactInquiryRepository;
import com.eventplanner.service.ContactInquiryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ContactInquiryServiceImpl implements ContactInquiryService {

    private final ContactInquiryRepository contactInquiryRepository;

    public ContactInquiryServiceImpl(ContactInquiryRepository contactInquiryRepository) {
        this.contactInquiryRepository = contactInquiryRepository;
    }

    @Override
    public ContactInquiry submitInquiry(ContactForm form) {
        ContactInquiry inquiry = new ContactInquiry();
        inquiry.setFullName(form.getFullName().trim());
        inquiry.setEmail(form.getEmail().trim());
        inquiry.setPhone(form.getPhone().trim());
        inquiry.setCity(form.getCity().trim());
        inquiry.setOccasionType(form.getOccasionType().trim());
        inquiry.setEventDate(form.getEventDate());
        inquiry.setPreferredContactMethod(form.getPreferredContactMethod().trim());
        inquiry.setSubject(form.getSubject().trim());
        inquiry.setMessage(form.getMessage().trim());
        return contactInquiryRepository.save(inquiry);
    }
}
