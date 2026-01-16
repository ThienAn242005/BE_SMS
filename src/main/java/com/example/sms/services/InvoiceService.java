package com.example.sms.services;

import java.io.InputStream;

import org.springframework.stereotype.Service;

@Service
public class InvoiceService {

    public boolean verifyInvoiceHash(Long id, String hash) {
        return true;
    }

    public Object getInvoiceData(Long id) {
        return null;
    }

    public byte[] generateInvoiceImage(Long id) {
        try {
            InputStream in = getClass()
                    .getClassLoader()
                    .getResourceAsStream("static/sample.png");

            if (in == null) {
                throw new RuntimeException("Không tìm thấy file static/sample.png");
            }

            return in.readAllBytes();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
