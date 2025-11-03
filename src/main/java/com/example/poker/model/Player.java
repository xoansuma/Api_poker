package com.example.poker.model;

import java.util.ArrayList;
import java.util.List;


public class Player {
private final int id;
private int banca;
private final List<Carta> mano = new ArrayList<>();
private boolean activo = true;


public Player(int banca, int id) {
this.banca = banca;
this.id = id;
}


public int getId() { return id; }
public int getBanca() { return banca; }
public void sumarBanca(int v) { banca += v; }
public void restarBanca(int v) { banca -= v; }
public List<Carta> getMano() { return List.copyOf(mano); }
public void recibirCarta(Carta c) { mano.add(c); }
public void limpiarMano() { mano.clear(); }
public boolean isActivo() { return activo; }
public void activar() { activo = true; }
public void desactivar() { activo = false; }
}
