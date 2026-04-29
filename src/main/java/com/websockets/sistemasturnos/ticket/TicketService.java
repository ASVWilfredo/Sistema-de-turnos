package com.websockets.sistemasturnos.ticket;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.websockets.sistemasturnos.api.dto.BoardItemDTO;
import com.websockets.sistemasturnos.api.dto.TicketResponseDTO;
import com.websockets.sistemasturnos.person.Person;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class TicketService {
    private final TicketRepository ticketRepository;
    private final AtomicInteger counter = new AtomicInteger(10);
    private final SimpMessagingTemplate ws;

    public TicketResponseDTO create(final Person person) {
        char prefix = 'A';
        while(true) {
            String code = prefix + String.valueOf(counter.incrementAndGet());
            try {
                Ticket t =  Ticket.builder().code(code).status(TicketStatus.CREATED).createdAt(Instant.now()).calledAt(Instant.now()).person(person).build();
                return buildTicketResponseDTO(ticketRepository.save(t));
            } catch (DataIntegrityViolationException ex) {
                // Si el código ya existe, intentamos con el siguiente número

            }
        }
    }

    public TicketResponseDTO callNext(final int moduleNumber) {
        Ticket t = ticketRepository.findFirstByStatusOrderByCreatedAtAsc(TicketStatus.CREATED)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No hay tickets pendientes"));
        t.setStatus(TicketStatus.CALLED);
        t.setCalledAt(Instant.now());
        t.setModuleNumber(moduleNumber);
        t = ticketRepository.save(t);
        // Hacer logica para enviar al websocket el ticket llamado
        BoardItemDTO dto = new BoardItemDTO(t.getCode(), t.getModuleNumber(), t.getPerson().getName() + " " + t.getPerson().getLastname());
        ws.convertAndSend("/topic/board", dto);
        return buildTicketResponseDTO(t);
    }

    public TicketResponseDTO serve(Long id) {
        Ticket t = ticketRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el ticket"));
        t.setStatus(TicketStatus.SERVED);
        t.setServedAt(Instant.now());
        return buildTicketResponseDTO(t);
    }

    public List<BoardItemDTO> lastCalled(final int limit) {
        return ticketRepository.findTop10ByStatusOrderByCalledAtDesc(TicketStatus.CALLED).stream().map(t -> new BoardItemDTO(t.getCode(),
         t.getModuleNumber(), t.getPerson().getName() + " " + t.getPerson().getLastname())).toList();
    }

    private TicketResponseDTO buildTicketResponseDTO(Ticket ticket) {
        return new TicketResponseDTO(ticket.getId(), ticket.getCode(), ticket.getStatus(), ticket.getCreatedAt(), ticket.getCalledAt(), ticket
        .getServedAt(), ticket.getModuleNumber(), ticket.getPerson().getName() + " " + ticket.getPerson().getLastname());
    }
}
 