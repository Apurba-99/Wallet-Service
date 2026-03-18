package com.rs.payments.wallet.dto;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferResponseDTO {

	  	private UUID fromWalletId;
	    private UUID toWalletId;
	    private BigDecimal amount;
	    private BigDecimal senderBalance;
	    private BigDecimal receiverBalance;
	    
	    
}
