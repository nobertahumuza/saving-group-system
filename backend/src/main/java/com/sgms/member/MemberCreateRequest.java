package com.sgms.member;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class MemberCreateRequest {
    @NotBlank
    private String fullName;
    private String phoneNumber;
    @Email
    private String email;
    private String address;
    private LocalDate registrationDate;
    @Min(1)
    @Max(20)
    private int numberOfSlots = 1;
    private BigDecimal monthlyAmountPerSlot; // optional override, defaults from settings
    @NotBlank
    private String initialPassword; // for member login account

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate registrationDate) { this.registrationDate = registrationDate; }
    public int getNumberOfSlots() { return numberOfSlots; }
    public void setNumberOfSlots(int numberOfSlots) { this.numberOfSlots = numberOfSlots; }
    public BigDecimal getMonthlyAmountPerSlot() { return monthlyAmountPerSlot; }
    public void setMonthlyAmountPerSlot(BigDecimal monthlyAmountPerSlot) { this.monthlyAmountPerSlot = monthlyAmountPerSlot; }
    public String getInitialPassword() { return initialPassword; }
    public void setInitialPassword(String initialPassword) { this.initialPassword = initialPassword; }
}
