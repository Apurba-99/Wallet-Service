package com.rs.payments.wallet.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rs.payments.wallet.dto.AmountRequestDTO;
import com.rs.payments.wallet.dto.BalanceResponseDTO;
import com.rs.payments.wallet.dto.TransferResponseDTO;
import com.rs.payments.wallet.exception.ResourceNotFoundException;
import com.rs.payments.wallet.model.Transaction;
import com.rs.payments.wallet.model.User;
import com.rs.payments.wallet.model.Wallet;
import com.rs.payments.wallet.repository.TransactionRepository;
import com.rs.payments.wallet.repository.UserRepository;
import com.rs.payments.wallet.repository.WalletRepository;

@ExtendWith(MockitoExtension.class)
class WalletServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private WalletRepository walletRepository;

    @InjectMocks
    private WalletServiceImpl walletService;
    
    @Mock
    private TransactionRepository transactionRepository;

    @Test
    @DisplayName("Should create wallet for existing user")
    void shouldCreateWalletForExistingUser() {
        // Given
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        // The service saves the user, which cascades to wallet. 
        // We mock save to return the user.
        when(userRepository.save(user)).thenReturn(user);

        // When
        Wallet result = walletService.createWalletForUser(userId);

        // Then
        assertNotNull(result);
        assertEquals(BigDecimal.ZERO, result.getBalance());
        assertEquals(walletService.createWalletForUser(userId).getBalance(), BigDecimal.ZERO);
        
        // Verify interactions
        verify(userRepository, times(2)).findById(userId); // Called twice due to second assert
        verify(userRepository, times(2)).save(user);
    }

    @Test
    @DisplayName("Should throw exception when user not found")
    void shouldThrowExceptionWhenUserNotFound() {
        // Given
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> walletService.createWalletForUser(userId));
        verify(userRepository, never()).save(any());
    }
    
    @Test
    void testDepositAmount_success() {
        UUID userId = UUID.randomUUID();

        Wallet wallet = new Wallet();
        wallet.setBalance(BigDecimal.valueOf(100));

        AmountRequestDTO request = new AmountRequestDTO();
        request.setAmount(BigDecimal.valueOf(50));

        when(walletRepository.findByUserId(userId))
                .thenReturn(Optional.of(wallet));

        Wallet result = walletService.depositAmountForUser(userId, request);

        assertEquals(BigDecimal.valueOf(150), result.getBalance());
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }
    
    @Test
    void testWithdraw_success() {
        UUID userId = UUID.randomUUID();

        Wallet wallet = new Wallet();
        wallet.setBalance(BigDecimal.valueOf(100));

        AmountRequestDTO request = new AmountRequestDTO();
        request.setAmount(BigDecimal.valueOf(40));

        when(walletRepository.findByUserId(userId))
                .thenReturn(Optional.of(wallet));

        Wallet result = walletService.withdrawAmountForUser(userId, request);

        assertEquals(BigDecimal.valueOf(60), result.getBalance());
        verify(transactionRepository).save(any(Transaction.class));
    }
    
    @Test
    void testTransfer_success() {
        UUID senderId = UUID.randomUUID();
        UUID receiverId = UUID.randomUUID();

        Wallet sender = new Wallet();
        sender.setId(senderId);
        sender.setBalance(BigDecimal.valueOf(200));

        Wallet receiver = new Wallet();
        receiver.setId(receiverId);
        receiver.setBalance(BigDecimal.valueOf(100));

        AmountRequestDTO request = new AmountRequestDTO();
        request.setFromWalletId(senderId);
        request.setToWalletId(receiverId);
        request.setAmount(BigDecimal.valueOf(50));

        when(walletRepository.findById(senderId)).thenReturn(Optional.of(sender));
        when(walletRepository.findById(receiverId)).thenReturn(Optional.of(receiver));

        TransferResponseDTO response =
                walletService.peerToPeerTransferAmountService(request);

        assertEquals(BigDecimal.valueOf(150), sender.getBalance());
        assertEquals(BigDecimal.valueOf(150), receiver.getBalance());
        verify(transactionRepository, times(2)).save(any(Transaction.class));
    }
    
    @Test
    void testGetBalance() {
        UUID id = UUID.randomUUID();

        Wallet wallet = new Wallet();
        wallet.setId(id);
        wallet.setBalance(BigDecimal.valueOf(500));

        when(walletRepository.findById(id)).thenReturn(Optional.of(wallet));

        BalanceResponseDTO response = walletService.getBalanceInquiryService(id);

        assertEquals(BigDecimal.valueOf(500), response.getBalance());
    }
}
