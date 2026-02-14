package com.project.marketplace.entity;

public enum VerificationStatus {
    PENDING,   // Student ne code dala hai, par Institute ne accept nahi kiya
    APPROVED,  // Institute ne accept kar liya
    REJECTED   // Institute ne reject kar diya (Wrong student)
}