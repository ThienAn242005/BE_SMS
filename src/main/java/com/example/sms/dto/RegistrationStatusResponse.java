package com.example.sms.dto;

import com.example.sms.model.RegistrationPeriod;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegistrationStatusResponse {
    private boolean isOpen;
    private RegistrationPeriod period;
}