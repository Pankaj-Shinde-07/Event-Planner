package com.eventplanner.service;

import com.eventplanner.dto.ContactForm;
import com.eventplanner.entity.ContactInquiry;

public interface ContactInquiryService {

    ContactInquiry submitInquiry(ContactForm form);
}
