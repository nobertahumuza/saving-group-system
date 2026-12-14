package com.sgms.member;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class MemberResponse {
    private Long id;
    private Long userId;
    private String membershipNumber;
    private String fullName;
    private String phoneNumber;
    private String email;
    private String address;
    private LocalDate registrationDate;
    private String status;
    private int slotCount;
    private BigDecimal totalMonthlyContribution;
    private List<SlotDto> slots;

    public static class SlotDto {
        public Long id;
        public int slotNumber;
        public BigDecimal monthlyAmount;
        public boolean active;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getMembershipNumber() { return membershipNumber; }
    public void setMembershipNumber(String membershipNumber) { this.membershipNumber = membershipNumber; }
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
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getSlotCount() { return slotCount; }
    public void setSlotCount(int slotCount) { this.slotCount = slotCount; }
    public BigDecimal getTotalMonthlyContribution() { return totalMonthlyContribution; }
    public void setTotalMonthlyContribution(BigDecimal totalMonthlyContribution) { this.totalMonthlyContribution = totalMonthlyContribution; }
    public List<SlotDto> getSlots() { return slots; }
    public void setSlots(List<SlotDto> slots) { this.slots = slots; }
}
