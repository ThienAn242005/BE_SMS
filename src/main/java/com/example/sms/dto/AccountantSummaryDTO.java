package com.example.sms.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountantSummaryDTO {
    private Double totalRevenue;
    private Double todayRevenue;
    private Long pendingInvoices;
    private Long paidInvoices;
}
