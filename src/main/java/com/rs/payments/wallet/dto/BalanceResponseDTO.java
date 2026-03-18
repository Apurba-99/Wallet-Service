package com.rs.payments.wallet.dto;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BalanceResponseDTO {

	   private UUID walletId;
	    private BigDecimal balance;
}
