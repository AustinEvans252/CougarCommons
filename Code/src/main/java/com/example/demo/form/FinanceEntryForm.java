package com.example.demo.form;

import com.example.demo.model.GroupFinance.EntryType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
/**
 * Captures and validates club ledger entry inputs, including income or expense
 * type, amount, description, and transaction date.
 */
public class FinanceEntryForm {
    @NotNull private EntryType entryType = EntryType.INCOME;
    @NotNull @DecimalMin("0.01") @Digits(integer=9, fraction=2)
    private BigDecimal amount;
    @NotBlank @Size(max=150) private String description;
    @NotNull @PastOrPresent @DateTimeFormat(iso=DateTimeFormat.ISO.DATE)
    private LocalDate occurredOn = LocalDate.now();
    public EntryType getEntryType() { return entryType; }
    public void setEntryType(EntryType v) { entryType=v; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal v) { amount=v; }
    public String getDescription() { return description; }
    public void setDescription(String v) { description=v; }
    public LocalDate getOccurredOn() { return occurredOn; }
    public void setOccurredOn(LocalDate v) { occurredOn=v; }
}
