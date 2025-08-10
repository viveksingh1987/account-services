package com.bank.account.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="account")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="account_number", nullable = false, unique = true)
    private String accountNumber;

    @Column(name="customer_name", nullable = false)
    private String customerName;

    @Column(name="account_alias")
    private String accountAlias;
}
