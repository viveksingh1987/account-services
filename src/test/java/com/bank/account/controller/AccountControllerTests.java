package com.bank.account.controller;

import com.bank.account.dto.AccountRequest;
import com.bank.account.dto.AccountResponse;
import com.bank.account.exception.AccountNotFoundException;
import com.bank.account.exception.InvalidRequestException;
import com.bank.account.exception.OffensiveNickNameException;
import com.bank.account.exception.TooManyAccountsException;
import com.bank.account.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
public class AccountControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    @Autowired
    private ObjectMapper objectMapper;

    private AccountRequest generateMockRequest() {
        AccountRequest request = new AccountRequest();
        request.setCustomerName("Test Name");
        request.setAccountAlias("saving");
        return  request;
    }

    private AccountResponse generateMockResponse() {
        return  AccountResponse.builder()
                .accountAlias("saving")
                .id(1L)
                .accountNumber("test-account")
                .customerName("Test Name")
                .build();
    }

    @Nested
    class CreateAccountTests {
        @Test
        void createAccount_success() throws Exception {

            Mockito.when(accountService.createAccount(Mockito.any(AccountRequest.class))).thenReturn(generateMockResponse());

            mockMvc.perform(post("/api/account")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(generateMockRequest())))
                    .andExpect(status().isCreated())
                    .andDo(print())
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.customerName").value("Test Name"))
                    .andExpect(jsonPath("$.accountAlias").value("saving"));;
        }

        @Test
        void createAccount_InvalidRequest() throws Exception {
            Mockito.when(accountService.createAccount(any()))
                    .thenThrow(new InvalidRequestException("Missing mandatory inputs.", "Customer Name is empty"));

            AccountRequest request = new AccountRequest();

            mockMvc.perform(post("/api/account")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"customerName\":\"\", \"accountAlias\":\"\"}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void createAccount_TooManyAccounts() throws Exception {

            Mockito.when(accountService.createAccount(any()))
                    .thenThrow(new TooManyAccountsException("Customer already has 5 accounts."));

            mockMvc.perform(post("/api/account")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(generateMockRequest())))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void createAccount_OffensiveAlias() throws Exception {

            AccountRequest request = new AccountRequest();
            request.setAccountAlias("badword123");
            request.setCustomerName("John");

            Mockito.when(accountService.createAccount(any()))
                    .thenThrow(new OffensiveNickNameException("Invalid Account nick name."));

            mockMvc.perform(post("/api/account")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }


    @Nested
    class GetAccountByIdTests {
        @Test
        void getAccountById_Success() throws Exception {
            Mockito.when(accountService.getAccountById(eq(1L))).thenReturn(generateMockResponse());

            mockMvc.perform(get("/api/account/1"))
                    .andExpect(status().isOk())
                    .andDo(print())
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.customerName").value("Test Name"))
                    .andExpect(jsonPath("$.accountAlias").value("saving"));
        }

        @Test
        void searchAccountById_NotFound() throws Exception {
            Mockito.when(accountService.getAccountById(999L)).thenThrow(new AccountNotFoundException("No account found for id: 999"));

            mockMvc.perform(get("/api/account/999")).andExpect(status().isNotFound());
        }
    }

    @Nested
    class GetAccountByCustomerNameTests {
        @Test
        void getAccountsByCustomerName_Success() throws Exception {
            AccountResponse account1 = new AccountResponse();
            account1.setId(1L);
            account1.setCustomerName("Bob");
            account1.setAccountAlias("Primary");
            account1.setAccountNumber("UUID-1111");

            AccountResponse account2 = new AccountResponse();
            account2.setId(2L);
            account2.setCustomerName("Bob");
            account2.setAccountAlias("Secondary");
            account2.setAccountNumber("UUID-2222");

            List<AccountResponse> accounts = List.of(account1, account2);

            Mockito.when(accountService.getAccountByCustomerName(eq("Bob"))).thenReturn(accounts);

            mockMvc.perform(get("/api/account/customer")
                            .param("customerName", "Bob"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].id").value(1L))
                    .andExpect(jsonPath("$[0].customerName").value("Bob"))
                    .andExpect(jsonPath("$[0].accountAlias").value("Primary"))
                    .andExpect(jsonPath("$[0].accountNumber").value("UUID-1111"))
                    .andExpect(jsonPath("$[1].id").value(2L))
                    .andExpect(jsonPath("$[1].customerName").value("Bob"))
                    .andExpect(jsonPath("$[1].accountAlias").value("Secondary"))
                    .andExpect(jsonPath("$[1].accountNumber").value("UUID-2222"));
        }

        @Test
        void searchAccountByCustomerName_NotFound() throws Exception {
            Mockito.when(accountService.getAccountByCustomerName("nonexists")).thenThrow(new AccountNotFoundException("No account found for customer"));
            mockMvc.perform(get("/api/account/customer").param("customerName","nonexistent")).andExpect(status().isOk());
        }
    }
}
