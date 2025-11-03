package com.example.poker.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class EvaluadorMano {
    
    public static class ResultadoMano {
        public int ranking;
        public List<Integer> valoresDesempate;
        
        public ResultadoMano(int ranking, List<Integer> valoresDesempate) {
            this.ranking = ranking;
            this.valoresDesempate = valoresDesempate;
        }
    }
    
    // Mapa para convertir valores String a numéricos
    private int valorANumero(String valor) {
        return switch (valor) {
            case "A" -> 14;
            case "K" -> 13;
            case "Q" -> 12;
            case "J" -> 11;
            default -> Integer.parseInt(valor);
        };
    }
    
    public Player determinarGanador(List<Player> jugadoresActivos, List<Carta> cartasMesa) {
        Player ganador = null;
        ResultadoMano mejorMano = null;
        
        for (Player jugador : jugadoresActivos) {
            List<Carta> manoCompleta = new ArrayList<>();
            manoCompleta.addAll(jugador.getMano());
            manoCompleta.addAll(cartasMesa);
            
            ResultadoMano resultado = evaluarMano(manoCompleta);
            
            if (mejorMano == null || esMejorMano(resultado, mejorMano)) {
                mejorMano = resultado;
                ganador = jugador;
            }
        }
        
        return ganador;
    }
    
    private boolean esMejorMano(ResultadoMano mano1, ResultadoMano mano2) {
        if (mano1.ranking != mano2.ranking) {
            return mano1.ranking > mano2.ranking;
        }
        
        for (int i = 0; i < mano1.valoresDesempate.size(); i++) {
            if (!mano1.valoresDesempate.get(i).equals(mano2.valoresDesempate.get(i))) {
                return mano1.valoresDesempate.get(i) > mano2.valoresDesempate.get(i);
            }
        }
        return false;
    }

    public String obtenerTipoMano(List<Carta> mano) {
        // Ordenar por valor numérico descendente
        mano.sort((c1, c2) -> valorANumero(c2.getValor()) - valorANumero(c1.getValor()));
        
        if (esEscaleraColor(mano) != null) return "ESCALERA COLOR";
        if (esPoker(mano) != null) return "POKER";
        if (esFullHouse(mano) != null) return "FULL HOUSE";
        if (esColor(mano) != null) return "COLOR";
        if (esEscalera(mano) != null) return "ESCALERA";
        if (esTrio(mano) != null) return "TRIO";
        if (esDoblePareja(mano) != null) return "DOBLE PAREJA";
        if (esPareja(mano) != null) return "PAREJA";
        return "CARTA ALTA (" + mano.get(0).getValor() + ")";
    }
    
    private ResultadoMano evaluarMano(List<Carta> mano) {
        // Ordenar cartas por valor numérico descendente
        mano.sort((c1, c2) -> valorANumero(c2.getValor()) - valorANumero(c1.getValor()));
        
        ResultadoMano resultado = esEscaleraColor(mano);
        if (resultado != null) return resultado;
        
        resultado = esPoker(mano);
        if (resultado != null) return resultado;
        
        resultado = esFullHouse(mano);
        if (resultado != null) return resultado;
        
        resultado = esColor(mano);
        if (resultado != null) return resultado;
        
        resultado = esEscalera(mano);
        if (resultado != null) return resultado;
        
        resultado = esTrio(mano);
        if (resultado != null) return resultado;
        
        resultado = esDoblePareja(mano);
        if (resultado != null) return resultado;
        
        resultado = esPareja(mano);
        if (resultado != null) return resultado;
        
        return esCartaAlta(mano);
    }
    
    private ResultadoMano esEscaleraColor(List<Carta> mano) {
        ResultadoMano escalera = esEscalera(mano);
        ResultadoMano color = esColor(mano);
        
        if (escalera != null && color != null) {
            return new ResultadoMano(9, escalera.valoresDesempate);
        }
        return null;
    }
    
    private ResultadoMano esPoker(List<Carta> mano) {
        Map<Integer, Integer> contador = contarValores(mano);
        for (Map.Entry<Integer, Integer> entry : contador.entrySet()) {
            if (entry.getValue() == 4) {
                int valorPoker = entry.getKey();
                List<Integer> kickers = mano.stream()
                    .map(carta -> valorANumero(carta.getValor()))  // ✅ Convertir String a int
                    .filter(v -> v != valorPoker)
                    .sorted(Comparator.reverseOrder())
                    .limit(1)
                    .collect(Collectors.toList());
                
                List<Integer> desempate = new ArrayList<>();
                desempate.add(valorPoker);
                desempate.addAll(kickers);
                return new ResultadoMano(8, desempate);
            }
        }
        return null;
    }
    
    private ResultadoMano esFullHouse(List<Carta> mano) {
        Map<Integer, Integer> contador = contarValores(mano);
        Integer trio = null, pareja = null;
        
        for (Map.Entry<Integer, Integer> entry : contador.entrySet()) {
            if (entry.getValue() == 3) {
                if (trio == null || entry.getKey() > trio) {
                    if (trio != null) pareja = trio;
                    trio = entry.getKey();
                }
            } else if (entry.getValue() == 2) {
                if (pareja == null || entry.getKey() > pareja) {
                    pareja = entry.getKey();
                }
            }
        }
        
        if (trio != null && pareja != null) {
            return new ResultadoMano(7, Arrays.asList(trio, pareja));
        }
        
        // Buscar dos trios
        if (contador.values().stream().filter(v -> v == 3).count() == 2) {
            List<Integer> trios = contador.entrySet().stream()
                .filter(e -> e.getValue() == 3)
                .map(Map.Entry::getKey)
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());
            return new ResultadoMano(7, Arrays.asList(trios.get(0), trios.get(1)));
        }
        
        return null;
    }
    
    private ResultadoMano esColor(List<Carta> mano) {
        Map<String, List<Carta>> cartasPorPalo = mano.stream()
            .collect(Collectors.groupingBy(Carta::getPalo));
        
        for (List<Carta> cartas : cartasPorPalo.values()) {
            if (cartas.size() >= 5) {
                List<Integer> valores = cartas.stream()
                    .map(carta -> valorANumero(carta.getValor()))  // ✅ Convertir String a int
                    .sorted(Comparator.reverseOrder())
                    .limit(5)
                    .collect(Collectors.toList());
                return new ResultadoMano(6, valores);
            }
        }
        return null;
    }
    
    private ResultadoMano esEscalera(List<Carta> mano) {
        Set<Integer> valoresUnicos = new HashSet<>();
        for (Carta carta : mano) {
            int valorNum = valorANumero(carta.getValor());
            valoresUnicos.add(valorNum);
            if (valorNum == 14) {
                valoresUnicos.add(1); // Añadir As como 1 también
            }
        }
        
        // Escalera normal (10-J-Q-K-A)
        for (int valor = 14; valor >= 5; valor--) {
            boolean escalera = true;
            for (int i = 0; i < 5; i++) {
                int valorNecesario = valor - i;
                if (!valoresUnicos.contains(valorNecesario)) {
                    escalera = false;
                    break;
                }
            }
            if (escalera) {
                return new ResultadoMano(5, Collections.singletonList(valor));
            }
        }
        
        // Escalera baja (A-2-3-4-5)
        if (valoresUnicos.contains(14) && valoresUnicos.contains(2) && 
            valoresUnicos.contains(3) && valoresUnicos.contains(4) && valoresUnicos.contains(5)) {
            return new ResultadoMano(5, Collections.singletonList(5));
        }
        
        return null;
    }
    
    private ResultadoMano esTrio(List<Carta> mano) {
        Map<Integer, Integer> contador = contarValores(mano);
        for (Map.Entry<Integer, Integer> entry : contador.entrySet()) {
            if (entry.getValue() == 3) {
                List<Integer> kickers = mano.stream()
                    .map(carta -> valorANumero(carta.getValor()))  // ✅ Convertir String a int
                    .filter(v -> !v.equals(entry.getKey()))
                    .sorted(Comparator.reverseOrder())
                    .limit(2)
                    .collect(Collectors.toList());
                
                List<Integer> desempate = new ArrayList<>();
                desempate.add(entry.getKey());
                desempate.addAll(kickers);
                return new ResultadoMano(4, desempate);
            }
        }
        return null;
    }
    
    private ResultadoMano esDoblePareja(List<Carta> mano) {
        Map<Integer, Integer> contador = contarValores(mano);
        List<Integer> parejas = contador.entrySet().stream()
            .filter(e -> e.getValue() == 2)
            .map(Map.Entry::getKey)
            .sorted(Comparator.reverseOrder())
            .collect(Collectors.toList());
        
        if (parejas.size() >= 2) {
            int mejorPareja = parejas.get(0);
            int segundaPareja = parejas.get(1);
            List<Integer> kickers = mano.stream()
                .map(carta -> valorANumero(carta.getValor()))  // ✅ Convertir String a int
                .filter(v -> !v.equals(mejorPareja) && !v.equals(segundaPareja))
                .sorted(Comparator.reverseOrder())
                .limit(1)
                .collect(Collectors.toList());
            
            List<Integer> desempate = new ArrayList<>();
            desempate.add(mejorPareja);
            desempate.add(segundaPareja);
            desempate.addAll(kickers);
            return new ResultadoMano(3, desempate);
        }
        return null;
    }
    
    private ResultadoMano esPareja(List<Carta> mano) {
        Map<Integer, Integer> contador = contarValores(mano);
        for (Map.Entry<Integer, Integer> entry : contador.entrySet()) {
            if (entry.getValue() == 2) {
                List<Integer> kickers = mano.stream()
                    .map(carta -> valorANumero(carta.getValor()))  // ✅ Convertir String a int
                    .filter(v -> !v.equals(entry.getKey()))
                    .sorted(Comparator.reverseOrder())
                    .limit(3)
                    .collect(Collectors.toList());
                
                List<Integer> desempate = new ArrayList<>();
                desempate.add(entry.getKey());
                desempate.addAll(kickers);
                return new ResultadoMano(2, desempate);
            }
        }
        return null;
    }
    
    private ResultadoMano esCartaAlta(List<Carta> mano) {
        List<Integer> valores = mano.stream()
            .map(carta -> valorANumero(carta.getValor()))  // ✅ Convertir String a int
            .sorted(Comparator.reverseOrder())
            .limit(5)
            .collect(Collectors.toList());
        return new ResultadoMano(1, valores);
    }
    
    private Map<Integer, Integer> contarValores(List<Carta> mano) {
        Map<Integer, Integer> contador = new HashMap<>();
        for (Carta carta : mano) {
            int valor = valorANumero(carta.getValor());  // ✅ Convertir String a int
            contador.put(valor, contador.getOrDefault(valor, 0) + 1);
        }
        return contador;
    }
}