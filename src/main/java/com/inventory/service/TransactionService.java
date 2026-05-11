package com.inventory.service;

import com.inventory.dto.InventoryTransactionResponseDTO;

import java.util.List;

public interface TransactionService {

    List<InventoryTransactionResponseDTO> findAll();
}
