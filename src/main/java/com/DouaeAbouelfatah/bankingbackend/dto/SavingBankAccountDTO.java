package com.DouaeAbouelfatah.bankingbackend.dto;

import lombok.Data;
import java.util.Date;

@Data
public class SavingBankAccountDTO {
    private String id;
    private double balance;
    private Date createdAt;
    private String createdBy;
    private String status;
    private CustomerDTO customer;
    private double interestRate;
}
