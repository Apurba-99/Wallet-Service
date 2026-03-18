package com.rs.payments.wallet.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.rs.payments.wallet.dto.AmountRequestDTO;
import com.rs.payments.wallet.dto.BalanceResponseDTO;
import com.rs.payments.wallet.dto.TransferResponseDTO;
import com.rs.payments.wallet.exception.InsufficientBalanceException;
import com.rs.payments.wallet.exception.ResourceDuplicateException;
import com.rs.payments.wallet.exception.ResourceNotFoundException;
import com.rs.payments.wallet.model.Transaction;
import com.rs.payments.wallet.model.TransactionType;
import com.rs.payments.wallet.model.User;
import com.rs.payments.wallet.model.Wallet;
import com.rs.payments.wallet.repository.TransactionRepository;
import com.rs.payments.wallet.repository.UserRepository;
import com.rs.payments.wallet.repository.WalletRepository;
import com.rs.payments.wallet.service.WalletService;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

@Service
public class WalletServiceImpl implements WalletService {

	private final UserRepository userRepository;
	private final WalletRepository walletRepository;
	private final TransactionRepository transactionRepository;

	public WalletServiceImpl(UserRepository userRepository, WalletRepository walletRepository,
			TransactionRepository transactionRepository) {
		this.userRepository = userRepository;
		this.walletRepository = walletRepository;
		this.transactionRepository = transactionRepository;
	}

	@Override
	public Wallet createWalletForUser(UUID userId) {
		User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));

		if (user.getWallet() == null) {
			Wallet wallet = new Wallet();
			wallet.setBalance(BigDecimal.ZERO);
			wallet.setUser(user);
			user.setWallet(wallet);

			user = userRepository.save(user); // Cascade saves wallet
			return user.getWallet();

		} else {
			throw new ResourceDuplicateException("User already has wallet");
		}
	}

	@Transactional
	@Override
	public Wallet depositAmountForUser(UUID userId, @Valid AmountRequestDTO request) {

		Wallet wallet = walletRepository.findByUserId(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
		wallet.setBalance(wallet.getBalance().add(request.getAmount()));

		saveTransaction(request, wallet, TransactionType.DEPOSIT, "deposit to wallet");

		return wallet;
	}

	@Transactional
	@Override
	public Wallet withdrawAmountForUser(UUID id, @Valid AmountRequestDTO request) {
		Wallet wallet = walletRepository.findByUserId(id)
				.orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

		BigDecimal withdrawalBalance = wallet.getBalance().subtract(request.getAmount());
		if (withdrawalBalance.compareTo(BigDecimal.ZERO) < 0) {
			throw new InsufficientBalanceException("Balance never goes negative");
		}
		wallet.setBalance(withdrawalBalance);
		saveTransaction(request, wallet, TransactionType.WITHDRAWAL, "withdrawal from wallet");

		return wallet;
	}

	@Transactional
	@Override
	public TransferResponseDTO peerToPeerTransferAmountService(@Valid AmountRequestDTO request) {

		if (request.getFromWalletId().equals(request.getToWalletId())) {
			throw new IllegalArgumentException("Cannot transfer to same wallet");
		}

		BigDecimal amount = request.getAmount();

		Wallet senderWallet = walletRepository.findById(request.getFromWalletId())
				.orElseThrow(() -> new ResourceNotFoundException("Sender Wallet not found"));

		Wallet receiverWallet = walletRepository.findById(request.getToWalletId())
				.orElseThrow(() -> new ResourceNotFoundException("Receiver Wallet not found"));

		if (senderWallet.getBalance().compareTo(amount) < 0) {
			throw new InsufficientBalanceException("Insufficient balance");
		}
		senderWallet.setBalance(senderWallet.getBalance().subtract(amount));
		saveTransaction(request, senderWallet, TransactionType.TRANSFER_OUT,
				"Sent to wallet " + receiverWallet.getId());
		receiverWallet.setBalance(receiverWallet.getBalance().add(amount));
		saveTransaction(request, receiverWallet, TransactionType.TRANSFER_IN,
				"Received from wallet " + senderWallet.getId());
		return new TransferResponseDTO(senderWallet.getId(), receiverWallet.getId(), amount, senderWallet.getBalance(),
				receiverWallet.getBalance());

	}

	private void saveTransaction(AmountRequestDTO request, Wallet wallet, TransactionType transactionType,
			String description) {
		Transaction transaction = new Transaction();
		transaction.setWallet(wallet);
		transaction.setAmount(request.getAmount());
		transaction.setType(transactionType);
		transaction.setTimestamp(LocalDateTime.now());
		transaction.setDescription(description);
		transactionRepository.save(transaction);
	}

	@Override
	public BalanceResponseDTO getBalanceInquiryService(UUID id) {

		Wallet wallet = walletRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
		return new BalanceResponseDTO(wallet.getId(), wallet.getBalance());
	}

}