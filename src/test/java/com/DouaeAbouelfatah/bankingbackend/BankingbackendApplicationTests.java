package com.DouaeAbouelfatah.bankingbackend;

import com.DouaeAbouelfatah.bankingbackend.dto.CustomerDTO;
import com.DouaeAbouelfatah.bankingbackend.dto.CurrentBankAccountDTO;
import com.DouaeAbouelfatah.bankingbackend.entities.Customer;
import com.DouaeAbouelfatah.bankingbackend.repositories.CustomerRepository;
import com.DouaeAbouelfatah.bankingbackend.services.BankAccountService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest
class BankingbackendApplicationTests {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private BankAccountService bankAccountService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUpAuthentication() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "admin",
                        "12345",
                        List.of(new SimpleGrantedAuthority("ADMIN"), new SimpleGrantedAuthority("USER"))
                )
        );
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void daoShouldSaveAndSearchCustomer() {
        Customer customer = new Customer();
        customer.setName("Douae Test");
        customer.setEmail("douae.test@example.com");
        customer.setCreatedBy("admin");

        customerRepository.save(customer);

        List<Customer> result = customerRepository.searchCustomer("%Douae%");

        assertThat(result).extracting(Customer::getEmail).contains("douae.test@example.com");
    }

    @Test
    void serviceShouldCreateAccountAndOperationsWithAuthenticatedUser() throws Exception {
        CustomerDTO customer = new CustomerDTO();
        customer.setName("Service Customer");
        customer.setEmail("service.customer@example.com");

        CustomerDTO savedCustomer = bankAccountService.saveCustomer(customer);
        CurrentBankAccountDTO account = bankAccountService.saveCurrentBankAccount(1000, 200, savedCustomer.getId());

        bankAccountService.debit(account.getId(), 100, "test debit");
        bankAccountService.credit(account.getId(), 50, "test credit");

        assertThat(savedCustomer.getCreatedBy()).isEqualTo("admin");
        assertThat(account.getCreatedBy()).isEqualTo("admin");
        assertThat(bankAccountService.getBankAccount(account.getId()).getBalance()).isEqualTo(950);
        assertThat(bankAccountService.accountHistory(account.getId()))
                .hasSize(2)
                .allSatisfy(operation -> assertThat(operation.getCreatedBy()).isEqualTo("admin"));
    }

    @Test
    void restShouldLoginAndReadCustomersWithJwt() throws Exception {
        String loginResponse = mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", "admin")
                        .param("password", "12345"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode jsonNode = objectMapper.readTree(loginResponse);
        String token = jsonNode.get("access-token").asText();

        mockMvc.perform(get("/customers").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }
}
