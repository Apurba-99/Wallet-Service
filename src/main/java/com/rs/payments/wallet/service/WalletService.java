package com.rs.payments.wallet.service;

import java.util.UUID;

import com.rs.payments.wallet.dto.AmountRequestDTO;
import com.rs.payments.wallet.dto.BalanceResponseDTO;
import com.rs.payments.wallet.dto.TransferResponseDTO;
import com.rs.payments.wallet.model.Wallet;

import jakarta.validation.Valid;

public interface WalletService {
	Wallet createWalletForUser(UUID userId);

	Wallet depositAmountForUser(UUID id, @Valid AmountRequestDTO request);

	Wallet withdrawAmountForUser(UUID id, @Valid AmountRequestDTO request);

	TransferResponseDTO peerToPeerTransferAmountService(@Valid AmountRequestDTO request);

	BalanceResponseDTO getBalanceInquiryService(UUID id);
}