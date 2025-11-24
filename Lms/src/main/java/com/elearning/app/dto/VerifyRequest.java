package com.elearning.app.dto;

import lombok.Data;

@Data
public class VerifyRequest {
    private String activationToken;
    private int otp;
}
