package com.mose.inventoryservice.service;

import com.mose.inventoryservice.repository.TicketRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.UUID;

@Service
public class InventoryService {
    private final TicketRepository ticketRepository;
    private final StringRedisTemplate redisTemplate;

    public InventoryService(TicketRepository ticketRepository, StringRedisTemplate redisTemplate) {
        this.ticketRepository = ticketRepository;
        this.redisTemplate = redisTemplate;
    }

    @Transactional
    public boolean lockTicket(UUID ticketId, UUID userId, int version) {
        // 1. DB lock
        boolean locked = ticketRepository.lockTicket(ticketId, userId, version);

        if (locked){
            // 2. Redis update (Shield)
            try{
                redisTemplate.opsForValue().set("ticket_lock:" + ticketId, userId.toString(), Duration.ofMinutes(5));
            } catch (Exception e){
                System.err.println("Redis failed, but DB lock secured.");
            }
        }

        return locked;
    }
}
