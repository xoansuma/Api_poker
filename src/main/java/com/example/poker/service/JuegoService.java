package com.example.poker.service;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.poker.dto.EstadoJuegoDTO;
import com.example.poker.model.Baraja;
import com.example.poker.model.Carta;
import com.example.poker.model.Dealer;
import com.example.poker.model.EvaluadorMano;
import com.example.poker.model.Player;


@Service
public class JuegoService {
private Baraja baraja;
private Dealer dealer;
private final List<Player> jugadores = new ArrayList<>();
private final List<Carta> mesaCartas = new ArrayList<>();
private int bote = 0;
private final int ciega = 50;
private int apuestaMaximaActual = 0;
private int button = 0;
private int numJugadores;


    public void iniciarJuego(int numJugadores, int bancaInicial) {
        jugadores.clear();
        mesaCartas.clear();
        bote = 0;
        apuestaMaximaActual = 0;
        button = 0;
        this.numJugadores = numJugadores;


        baraja = new Baraja();
        baraja.inicializarBaraja();
        baraja.barajar();
        dealer = new Dealer(baraja);


        for (int i = 0; i < numJugadores; i++) {
            jugadores.add(new Player(bancaInicial, i));
        }
    }


    public void repartirCartas() {
    // Reparte 2 cartas a cada jugador
        for (int r = 0; r < 2; r++) {
            for (Player p : jugadores) {
            Carta c = dealer.darCarta();
            if (c != null) p.recibirCarta(c);
            }
        }
    }


    public void flop() {
        dealer.quemar();
        apuestaMaximaActual = 0;
        for (int i = 0; i < 3; i++) {
            Carta c = dealer.darCarta();
            if (c != null) mesaCartas.add(c);
        }
    }


    public void turn() {
        dealer.quemar();
        apuestaMaximaActual = 0;
        Carta c = dealer.darCarta();
        if (c != null) mesaCartas.add(c);
    }


    public void river() {
        dealer.quemar();
        apuestaMaximaActual = 0;
        Carta c = dealer.darCarta();
        if (c != null) mesaCartas.add(c);
    }

    public void aplicarCiegas(){
        for (int i = 0; i < this.numJugadores; i++) {
            int posicionActual = (button + i +1) % numJugadores;
            if(i==0){
                jugadores.get(posicionActual).restarBanca(ciega/2);
                this.bote += ciega/2;
            }
            if(i==1){ 
                jugadores.get(posicionActual).restarBanca(ciega);
                this.bote += ciega;
                break;
            }
        }
    }

    public void procesarAccionJugador(int idJugador, String accion, int cantidad) {
        Player jugador = jugadores.get(idJugador);

        switch (accion) {
            case "BET" -> procesarApuesta(jugador, cantidad);
            case "VER" -> procesarApuesta(jugador, apuestaMaximaActual);
            case "PASAR" -> {
        }
            case "FOLD" -> jugador.desactivar();
        }
    }

    private void procesarApuesta(Player jugador, int cantidad) {
        if (cantidad > apuestaMaximaActual) apuestaMaximaActual = cantidad;
        jugador.restarBanca(cantidad);
        bote += cantidad;
    }

    public Map<String, Object> determinarGanadorYRepartirBote() {
    List<Player> jugadoresActivos = jugadores.stream()
        .filter(jugador -> !jugador.isActivo())
        .collect(Collectors.toList());
    
    Map<String, Object> resultado = new HashMap<>();
    
    if (jugadoresActivos.size() == 1) {
        // Caso simple: solo un jugador activo
        Player ganador = jugadoresActivos.get(0);
        ganador.sumarBanca(bote);
        
        resultado.put("ganadorId", ganador.getId());
        resultado.put("boteGanado", bote);
        resultado.put("razon", "Único jugador activo");
        resultado.put("tipoMano", "-");
        
        bote = 0;
    } else {
        // Evaluar la mejor mano
        EvaluadorMano evaluador = new EvaluadorMano();
        Player ganador = evaluador.determinarGanador(jugadoresActivos, mesaCartas);
        
        if (ganador != null) {
            List<Carta> manoGanadora = new ArrayList<>();
            manoGanadora.addAll(ganador.getMano());
            manoGanadora.addAll(mesaCartas);
            
            String tipoMano = evaluador.obtenerTipoMano(manoGanadora);
            
            ganador.sumarBanca(bote);
            
            resultado.put("ganadorId", ganador.getId());
            resultado.put("boteGanado", bote);
            resultado.put("razon", "Mejor mano");
            resultado.put("tipoMano", tipoMano);
            resultado.put("cartasGanadoras", manoGanadora);
            
            bote = 0;
        }
    }
    
    // ✅ CORREGIDO: Esta línea DEBE estar DENTRO del método
    resultado.put("nuevoEstado", getEstado());
    
    // Resetear para nueva ronda
    inicioRonda();
    
    return resultado;
}

    private void inicioRonda(){
        dealer.inicializar();
        apuestaMaximaActual = 0;
        for (int i = 0; i < numJugadores; i++) {
            int posicionActual = (button + i) % numJugadores;
            jugadores.get(posicionActual).activar();
            jugadores.get(posicionActual).limpiarMano();
        }
    }

    public EstadoJuegoDTO getEstado() {
        return new EstadoJuegoDTO(jugadores, mesaCartas, bote, apuestaMaximaActual);
    }

}
