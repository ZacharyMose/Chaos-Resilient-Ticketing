package com.mose.inventoryservice.controller;

import com.mose.inventoryservice.service.InventoryService;
import jakarta.servlet.Servlet;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/inventory")
public class InventoryController {
    private final InventoryService inventoryService;
    private final Servlet servlet;

    public InventoryController(InventoryService inventoryService, Servlet servlet) {
        this.inventoryService = inventoryService;
        this.servlet = servlet;
    }

    public ResponseEntity<String> lockTicket(@PathVariable UUID id, @RequestParam UUID userId,@RequestParam int version){
        boolean success= inventoryService.lockTicket(id, userId, version);
        return  success ? ResponseEntity.ok("LOCKED") : ResponseEntity.status(409).body("FAILED");
    }
}
