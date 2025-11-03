package com.example.poker.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.poker.dto.EstadoJuegoDTO;
import com.example.poker.service.JuegoService;

@RestController
@RequestMapping("/api/juego")
@CrossOrigin(origins = "*")
public class JuegoController {

    @Autowired
    private JuegoService juegoService;

    @PostMapping("/iniciar")
    public ResponseEntity<?> iniciar(@RequestParam int jugadores, @RequestParam int banca) {
        juegoService.iniciarJuego(jugadores, banca);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/repartir")
    public ResponseEntity<?> repartir() {
        juegoService.repartirCartas();
        return ResponseEntity.ok().build();
    }

    @PostMapping("/aplicarCiegas")
    public ResponseEntity<?> aplicarCiegas() {
        juegoService.aplicarCiegas();
        return ResponseEntity.ok().build();
    }

    @PostMapping("/flop")
    public ResponseEntity<?> flop() {
        juegoService.flop();
        return ResponseEntity.ok().build();
    }

    @PostMapping("/turn")
    public ResponseEntity<?> turn() {
        juegoService.turn();
        return ResponseEntity.ok().build();
    }

    @PostMapping("/river")
    public ResponseEntity<?> river() {
        juegoService.river();
        return ResponseEntity.ok().build();
    }

    @PostMapping("/accion")
    public ResponseEntity<?> accion(@RequestParam int idJugador,
                                   @RequestParam String accion,
                                   @RequestParam(required = false, defaultValue = "0") int cantidad) {
        juegoService.procesarAccionJugador(idJugador, accion, cantidad);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/mostrarGanador")
    public ResponseEntity<?> ganador() {
        juegoService.determinarGanadorYRepartirBote();
        return ResponseEntity.ok().build();
    }

    @GetMapping("/estado")
    public EstadoJuegoDTO estado() {
        return juegoService.getEstado();
    }
}