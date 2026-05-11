package com.inventory.dto;

import com.inventory.entity.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryTransactionResponseDTO {

    private Long id;
    private Long productId;
    private String productName;
    private TransactionType type;
    private Integer quantityChanged;
    private LocalDateTime timestamp;
}
