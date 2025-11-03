package com.example.poker.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class Baraja {
private final List<Carta> cartas = new ArrayList<>();


public void inicializarBaraja() {
cartas.clear();
String[] valores = {"2","3","4","5","6","7","8","9","10","J","Q","K","A"};
String[] palos = {"♣","♦","♥","♠"};
for (String p : palos) for (String v : valores) cartas.add(new Carta(v, p));
}


public void barajar() { Collections.shuffle(cartas); }
public Carta robar() {
if (cartas.isEmpty()) return null;
return cartas.remove(0);
}
public void quemar() { if (!cartas.isEmpty()) cartas.remove(0); }
}
