package com.example.poker.model;

public class Carta {
private final String valor; // "A", "2", ... "K"
private final String palo; // "♣", "♦", "♥", "♠"


public Carta(String valor, String palo) {
this.valor = valor;
this.palo = palo;
}


public String getValor() { return valor; }
public String getPalo() { return palo; }


@Override
public String toString() {
return valor + palo;
}
}
