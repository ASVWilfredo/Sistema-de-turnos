package com.websockets.sistemasturnos.api.dto;

import java.time.Instant;

import com.websockets.sistemasturnos.ticket.TicketStatus;

public record TicketResponseDTO(Long id, String code, TicketStatus status,  Instant createdAt, Instant calledAt, Instant serveAt, 
    Integer moduleNumber, String fullName) {
}
