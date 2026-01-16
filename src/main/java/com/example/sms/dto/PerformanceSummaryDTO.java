// src/main/java/com/example/sms/dto/PerformanceSummaryDTO.java
package com.example.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PerformanceSummaryDTO {
    
    private Long studentId;
    private int requiredCredits;
    private int accumulatedCredits;
    private int remainingCredits;
    private double gpaCumulative;

    // Constructor, Getters, và Setters (Hãy tạo chúng, tôi lược bớt ở đây)
    // ...
    
    // Ví dụ về Getters
   
    // ... các trường khác
}