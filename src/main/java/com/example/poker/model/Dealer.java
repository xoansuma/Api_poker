package com.example.poker.model;

public class Dealer {
private final Baraja baraja;


public Dealer(Baraja baraja) {
this.baraja = baraja;
}


public void inicializar() {
baraja.inicializarBaraja();
baraja.barajar();
}


public Carta darCarta() { return baraja.robar(); }
public void quemar() { baraja.quemar(); }
}
