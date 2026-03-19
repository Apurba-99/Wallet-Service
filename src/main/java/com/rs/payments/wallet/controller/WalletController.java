package com.rs.payments.wallet.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rs.payments.wallet.dto.AmountRequestDTO;
import com.rs.payments.wallet.dto.BalanceResponseDTO;
import com.rs.payments.wallet.dto.CreateWalletRequest;
import com.rs.payments.wallet.dto.TransferResponseDTO;
import com.rs.payments.wallet.model.Wallet;
import com.rs.payments.wallet.service.WalletService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/wallets")
@Tag(name = "Wallet Management", description = "APIs for managing user wallets")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @Operation(
            summary = "Create a new wallet for a user",
            description = "Creates a new wallet for the specified user ID with a zero balance.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Wallet created successfully",
                            content = @Content(schema = @Schema(implementation = Wallet.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "User not found"
                    )
            }
    )
    @PostMapping
    public ResponseEntity<Wallet> createWallet(@Valid @RequestBody CreateWalletRequest request) {
        Wallet wallet = walletService.createWalletForUser(request.getUserId());
        return ResponseEntity.ok(wallet);
    }
    
    
    
    @Operation(
    	    summary = "Deposit money into wallet",
    	    description = "Adds the specified amount to the user's wallet balance.",
    	    responses = {
    	        @ApiResponse(
    	            responseCode = "200",
    	            description = "Amount deposited successfully",
    	            content = @Content(schema = @Schema(implementation = Wallet.class))
    	        ),
    	        @ApiResponse(
    	            responseCode = "404",
    	            description = "Wallet not found"
    	        )
    	    }
    	)
    @PostMapping("/{id}/deposit")
    public ResponseEntity<Wallet> depositAmount(@Valid @RequestBody AmountRequestDTO request, @PathVariable UUID id) {
    	Wallet wallet = walletService.depositAmountForUser(id,request);
        return ResponseEntity.ok(wallet);
    }
    
    
    
    
    @Operation(
    	    summary = "Withdraw money from wallet",
    	    description = "Deducts the specified amount from the wallet balance if sufficient funds exist.",
    	    responses = {
    	        @ApiResponse(
    	            responseCode = "200",
    	            description = "Amount withdrawn successfully",
    	            content = @Content(schema = @Schema(implementation = Wallet.class))
    	        ),
    	        @ApiResponse(
    	            responseCode = "400",
    	            description = "Insufficient balance"
    	        ),
    	        @ApiResponse(
    	            responseCode = "404",
    	            description = "Wallet not found"
    	        )
    	    }
    	)
    @PostMapping("/{id}/withdraw")
    public ResponseEntity<Wallet> withdrawAmount(@Valid @RequestBody AmountRequestDTO request, @PathVariable UUID id) {
    	Wallet wallet = walletService.withdrawAmountForUser(id,request);
        return ResponseEntity.ok(wallet);
    }
    
    @Operation(
    	    summary = "Transfer money between wallets",
    	    description = "Transfers amount from one wallet to another wallet.",
    	    responses = {
    	        @ApiResponse(
    	            responseCode = "200",
    	            description = "Transfer successful",
    	            content = @Content(schema = @Schema(implementation = TransferResponseDTO.class))
    	        ),
    	        @ApiResponse(
    	            responseCode = "400",
    	            description = "Invalid request or insufficient balance"
    	        ),
    	        @ApiResponse(
    	            responseCode = "404",
    	            description = "Wallet not found"
    	        )
    	    }
    	)
    @PostMapping("/transfers")
    public ResponseEntity<TransferResponseDTO> peerToPeerTransferAmount(@Valid @RequestBody AmountRequestDTO request) {
    	TransferResponseDTO wallet = walletService.peerToPeerTransferAmountService(request);
        return ResponseEntity.ok(wallet);
    }
    
    
    @Operation(
    	    summary = "Get wallet balance",
    	    description = "Fetches the current balance of the specified wallet.",
    	    responses = {
    	        @ApiResponse(
    	            responseCode = "200",
    	            description = "Balance retrieved successfully",
    	            content = @Content(schema = @Schema(implementation = BalanceResponseDTO.class))
    	        ),
    	        @ApiResponse(
    	            responseCode = "404",
    	            description = "Wallet not found"
    	        )
    	    }
    	)
    @GetMapping("/{id}/balance")
    public ResponseEntity<BalanceResponseDTO> getBalanceInquiry(@PathVariable UUID id){
    	BalanceResponseDTO response = walletService.getBalanceInquiryService(id);
    	return ResponseEntity.ok(response);
    }
    
}