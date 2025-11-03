package com.example.poker.dto;


import java.util.List;

import com.example.poker.model.Carta;
import com.example.poker.model.Player;


public class EstadoJuegoDTO {
private List<Player> jugadores;
private List<Carta> mesa;
private int bote;
private int apuestaMaxima;

public EstadoJuegoDTO(List<Player> jugadores, List<Carta> mesa, int bote, int apuestaMaxima) {
    this.jugadores = jugadores;
    this.mesa = mesa;
    this.bote = bote;
    this.apuestaMaxima = apuestaMaxima;
}


public List<Player> getJugadores() { return jugadores; }
public List<Carta> getMesa() { return mesa; }
public int getBote() { return bote; }
public int getApuestaMaxima() { return apuestaMaxima; }


public void setJugadores(List<Player> jugadores) { this.jugadores = jugadores; }
public void setMesa(List<Carta> mesa) { this.mesa = mesa; }
public void setBote(int bote) { this.bote = bote; }
public void setApuestaMaxima(int apuestaMaxima) { this.apuestaMaxima = apuestaMaxima; }
}
