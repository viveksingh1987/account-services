package com.bank.account.dto;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Getter
@Setter
public class AccountRequest {

    @NotBlank(message="Customer name is mandatory")
    private String customerName;

    @NotBlank(message = "Account nickname is mandatory")
    @Size(min = 5, max = 30, message = "Account nickname must be 5-30 characters")
    private String accountAlias;

}
