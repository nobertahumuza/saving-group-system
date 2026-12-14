package com.sgms.loan;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class LoanApplyRequest {
    @NotNull @DecimalMin("1000")
    private BigDecimal principalAmount;
    @NotBlank
    private String purpose;
    @Min(1) @Max(60)
    private int repaymentPeriodMonths;
    private String guarantorNames;

    public BigDecimal getPrincipalAmount() { return principalAmount; }
    public void setPrincipalAmount(BigDecimal principalAmount) { this.principalAmount = principalAmount; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public int getRepaymentPeriodMonths() { return repaymentPeriodMonths; }
    public void setRepaymentPeriodMonths(int repaymentPeriodMonths) { this.repaymentPeriodMonths = repaymentPeriodMonths; }
    public String getGuarantorNames() { return guarantorNames; }
    public void setGuarantorNames(String guarantorNames) { this.guarantorNames = guarantorNames; }
}
