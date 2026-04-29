package com.websockets.sistemasturnos.api;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.websockets.sistemasturnos.api.dto.BoardItemDTO;
import com.websockets.sistemasturnos.api.dto.PersonResponseDTO;
import com.websockets.sistemasturnos.api.dto.TicketResponseDTO;
import com.websockets.sistemasturnos.person.Person;
import com.websockets.sistemasturnos.person.PersonRepository;
import com.websockets.sistemasturnos.ticket.TicketService;

import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;


@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {
    private final TicketService ticketService;
    private final PersonRepository personRepository;

    @PostMapping
    public TicketResponseDTO create(@RequestBody final PersonResponseDTO dto) {
        Person p = personRepository.findByDni(dto.dni()).orElseGet(() -> {
            Person person = new Person();
            person.setDni(dto.dni());
            person.setName(dto.firstname());
            person.setLastname(dto.lastname());
            return personRepository.save(person);
        });
        return ticketService.create(p);
    }

    @GetMapping("/next")
    public TicketResponseDTO callNext(@RequestParam(name = "module") int module) {
        return ticketService.callNext(module);
    }

    @PostMapping("/{id}/serve")
    public TicketResponseDTO serve(@PathVariable(name = "id") final Long id) {
        return ticketService.serve(id);
    }

    @GetMapping("/board/last")
    public List<BoardItemDTO> lastCall(@RequestParam(name = "limit", defaultValue = "3") int limit) {
        return ticketService.lastCalled(limit);
    }
}
