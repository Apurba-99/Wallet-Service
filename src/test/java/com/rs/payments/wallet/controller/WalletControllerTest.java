package com.rs.payments.wallet.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import com.rs.payments.wallet.dto.AmountRequestDTO;
import com.rs.payments.wallet.dto.CreateWalletRequest;
import com.rs.payments.wallet.model.Wallet;
import com.rs.payments.wallet.service.WalletService;

import io.swagger.v3.oas.models.media.MediaType;

@ExtendWith(MockitoExtension.class)
class WalletControllerTest {

    @Mock
    private WalletService walletService;

    @InjectMocks
    private WalletController walletController;

    @Test
    @DisplayName("Should create wallet")
    void shouldCreateWallet() {
        // Given
        UUID userId = UUID.randomUUID();
        UUID walletId = UUID.randomUUID();
        CreateWalletRequest request = new CreateWalletRequest();
        request.setUserId(userId);

        Wallet wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setBalance(BigDecimal.ZERO);

        when(walletService.createWalletForUser(userId)).thenReturn(wallet);

        // When
        ResponseEntity<Wallet> response = walletController.createWallet(request);

        // Then
        assertEquals(200, response.getStatusCode().value());
        assertEquals(wallet, response.getBody());
        verify(walletService, times(1)).createWalletForUser(userId);
    }
    
    @Test
    void testDepositAmount() throws Exception {
        UUID userId = UUID.randomUUID();

        AmountRequestDTO request = new AmountRequestDTO();
        request.setAmount(100.0);

        Wallet wallet = new Wallet();
        wallet.setBalance(100.0);

        Mockito.when(walletService.depositAmountForUser(Mockito.eq(userId), Mockito.any()))
                .thenReturn(wallet);

        mockMvc.perform(post("/" + userId + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(100.0));
    }
    
    @Test
    void testWithdrawAmount() throws Exception {
        UUID userId = UUID.randomUUID();

        AmountRequestDTO request = new AmountRequestDTO();
        request.setAmount(50.0);

        Wallet wallet = new Wallet();
        wallet.setBalance(50.0);

        Mockito.when(walletService.withdrawAmountForUser(Mockito.eq(userId), Mockito.any()))
                .thenReturn(wallet);

        mockMvc.perform(post("/" + userId + "/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(50.0));
    }
    
    
    @Test
    void testPeerToPeerTransfer() throws Exception {
        AmountRequestDTO request = new AmountRequestDTO();
        request.setAmount(200.0);

        TransferResponseDTO response = new TransferResponseDTO();
        response.setStatus("SUCCESS");

        Mockito.when(walletService.peerToPeerTransferAmountService(Mockito.any()))
                .thenReturn(response);

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }
    
    @Test
    void testGetBalance() throws Exception {
        UUID userId = UUID.randomUUID();

        BalanceResponseDTO response = new BalanceResponseDTO();
        response.setBalance(500.0);

        Mockito.when(walletService.getBalanceInquiryService(userId))
                .thenReturn(response);

        mockMvc.perform(get("/" + userId + "/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(500.0));
    }
}
