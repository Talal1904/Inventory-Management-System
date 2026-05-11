package com.inventory.service;

import com.inventory.dto.InventoryTransactionResponseDTO;
import com.inventory.entity.InventoryTransaction;
import com.inventory.repository.InventoryTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final InventoryTransactionRepository transactionRepository;

    public TransactionServiceImpl(InventoryTransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryTransactionResponseDTO> findAll() {
        return transactionRepository.findAllByOrderByTimestampDesc().stream()
                .map(this::toDto)
                .toList();
    }

    private InventoryTransactionResponseDTO toDto(InventoryTransaction tx) {
        return InventoryTransactionResponseDTO.builder()
                .id(tx.getId())
                .productId(tx.getProduct().getId())
                .productName(tx.getProduct().getName())
                .type(tx.getType())
                .quantityChanged(tx.getQuantityChanged())
                .timestamp(tx.getTimestamp())
                .build();
    }
}
