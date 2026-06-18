package com.DouaeAbouelfatah.bankingbackend.dto;

import lombok.Data;
import java.util.Date;

@Data
public class AccountOperationDTO {
    private Long id;
    private Date operationDate;
    private double amount;
    private String createdBy;
    private String type;
    private String description;
}
