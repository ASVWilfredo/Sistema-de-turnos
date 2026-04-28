package com.websockets.sistemasturnos.api;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.websockets.sistemasturnos.api.dto.PersonResponseDTO;
import com.websockets.sistemasturnos.person.Person;
import com.websockets.sistemasturnos.person.PersonRepository;

import lombok.RequiredArgsConstructor;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping("/api/persons")
@RequiredArgsConstructor
public class PersonController {
    private final PersonRepository personRepository;

    @GetMapping("/searchByDNI/{dni}")
    public PersonResponseDTO searchByDNI(@PathVariable(name = "dni") final String dni) {
        if(!dni.matches("\\d{8}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dni must be 8 digits");
        }
        Optional<Person> person = personRepository.findByDni(dni);
        if(person.isPresent()) {
            return new PersonResponseDTO(person.get().getDni(), person.get().getName(), person.get().getLastname());
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Dni not found");
        }
    }
    
}
