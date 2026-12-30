// Copyright (c) 2026 Equipe Quinze Coroas. Todos os direitos reservados.
// Trecho para leitura. Copiar, modificar, usar ou redistribuir so com autorizacao por escrito. Veja LICENSE.

package br.reino.rpg.convivio;

import br.reino.rpg.base.Base;
import br.reino.rpg.base.Data;
import br.reino.rpg.base.Registro.Fato;
import br.reino.rpg.jornal.Jornal;
import br.reino.rpg.mercado.Mercado;
import br.reino.rpg.mercado.Setor;
import br.reino.rpg.mundo.continente.Praca;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * O que se conta na rua. Todo boato nasce de um fato que o servidor anotou, anda de lugar em lugar com o tempo e entorta no
 * caminho: longe de onde aconteceu os numeros crescem e os nomes se perdem. Boato nunca serve de prova para a guarda.
 */
public final class Boatos {
    /** Quantos blocos a conversa anda por dia. */
    private static final double PASSO = 2500;
    /** Ate quando ainda se fala de uma coisa. */
    private static final int VELHO = 12;
    private static final Pattern NUMERO = Pattern.compile("\\b\\d[\\d.]*\\b");
    private static final String[] PERTO = {"Eu vi: ", "É verdade mesmo: ", "Todo mundo aqui sabe. ", ""};
    private static final String[] MEIO = {"Dizem que foi assim: ", "O carteiro contou: ", "Ouvi na taverna: ", "Um viajante jurou: "};
    private static final String[] LONGE = {"Meu primo tem um amigo que disse: ", "Não sei se é verdade, mas: ", "Contaram na estrada: ", "Olha o que inventaram: "};
    private static final String[] RABO = {" E tinha até dragão no meio!", " Pelo menos foi o que me disseram.", " Dizem que choveu sapo no mesmo dia.", " Mas cada um conta de um jeito.", " E ninguém fala disso em voz alta."};

    public record Boato(String texto, int torto) {}

    private record Guardado(long hora, List<Boato> lista) {}

    /** Por lugar, os boatos desta hora. So entra aqui o lugar onde alguem conversou. */
    private static final Map<Integer, Guardado> PRONTOS = new HashMap<>();

    private Boatos() {}

    static void esquecer() {
        PRONTOS.clear();
    }

    /** Quantas vezes a historia ja mudou de boca ate chegar a {@code longe} blocos: 0 e a verdade. */
    static int torto(double longe) {
        return longe < 400 ? 0 : longe < 3000 ? 1 : longe < 7000 ? 2 : 3;
    }

    static boolean chegou(double longe, long idade) {
        return idade >= 0 && idade >= longe / PASSO * Data.DIA && idade < (long) VELHO * Data.DIA;
    }

    /** Do mais novo para o mais velho. */
    public static List<Boato> em(Base b, Praca c) {
        long hora = b.agora() / 1000;
        Guardado g = PRONTOS.get(c.numero());
        if (g != null && g.hora == hora) return g.lista;
        record Achado(Fato f, int torto) {}
        List<Achado> l = new ArrayList<>();
        for (int k = 0; k < Praca.CAPITAIS; k++) {
            for (Fato f : b.registro.buscar(String.valueOf(k), f -> f.peso() > 0 && b.agora() - f.tempo() < (long) VELHO * Data.DIA, 25)) {
                double longe = longe(c, f, k);
                if (chegou(longe, b.agora() - f.tempo())) l.add(new Achado(f, torto(longe)));
            }
        }
        l.sort((x, y) -> Long.compare(y.f.tempo() - y.torto * 6000L, x.f.tempo() - x.torto * 6000L));
        List<Boato> r = new ArrayList<>();
        for (Achado a : l) {
            String s = contar(a.f, a.torto, c.numero());
            if (!s.isEmpty() && r.stream().noneMatch(x -> x.texto.equals(s))) r.add(new Boato(s, a.torto));
            if (r.size() >= 8) break;
        }
        String preco = mercado(b, c);
        if (!preco.isEmpty()) r.add(Math.min(2, r.size()), new Boato(preco, 0));
        PRONTOS.put(c.numero(), new Guardado(hora, r));
        if (PRONTOS.size() > 60) PRONTOS.clear();
        return r;
    }

    private static double longe(Praca c, Fato f, int reino) {
        Praca de = Praca.doReino(reino).stream().filter(x -> x.nome().equals(f.lugar())).findFirst().orElse(Praca.de(reino));
        return de == null ? 0 : Math.hypot(de.x() - c.x(), de.z() - c.z());
    }

    /** A historia como se conta aqui. */
    static String contar(Fato f, int torto, int lugar) {
        String s = Jornal.texto(f);
        if (s.isEmpty()) return "";
        Random r = new Random(f.id() * 31 + lugar);
        String quem = f.dados().getString("quem");
        return entortar(s, quem, torto, r);
    }

    static String entortar(String s, String quem, int torto, Random r) {
        if (torto >= 2) {
            double vezes = 1 + torto * (0.5 + r.nextDouble());
            s = NUMERO.matcher(s).replaceAll(m -> {
                String n = m.group().replace(".", "");
                return n.length() > 9 ? Matcher.quoteReplacement(m.group()) : String.valueOf((long) Math.ceil(Long.parseLong(n) * vezes));
            }).replaceAll("\\d+%", "muito");
            if (!quem.isEmpty() && r.nextInt(3) < torto) s = s.replace(quem, r.nextBoolean() ? "alguém de fora" : "um sujeito que ninguém conhece");
        }
        String[] comeca = torto == 0 ? PERTO : torto == 1 ? MEIO : LONGE;
        s = comeca[r.nextInt(comeca.length)] + s;
        return torto >= 2 && r.nextInt(5) < torto ? s + RABO[r.nextInt(RABO.length)] : s;
    }

    /** Dica de comercio de verdade: um lugar por perto que paga bem. */
    private static String mercado(Base b, Praca c) {
        List<Praca> l = Praca.doReino(c.reino());
        Random r = new Random(b.relogio.dia() * 31 + c.numero());
        Praca o = l.get(r.nextInt(l.size()));
        if (o == c) return "";
        Setor melhor = null;
        double paga = 1.06;
        for (Setor s : Setor.values()) {
            double v = Mercado.venda(b.servidor, o, s);
            if (s != Setor.GERAL && v > paga) {
                paga = v;
                melhor = s;
            }
        }
        return melhor == null ? "" : "Vai para os lados de " + o.nome() + "? Estão pagando bem por " + melhor.nome.toLowerCase(java.util.Locale.ROOT) + ".";
    }
}
