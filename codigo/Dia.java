// Copyright (c) 2026 Equipe Quinze Coroas. Todos os direitos reservados.
// Trecho para leitura. Copiar, modificar, usar ou redistribuir so com autorizacao por escrito. Veja LICENSE.

package br.reino.rpg.morador;

import br.reino.rpg.base.Data;

/**
 * As rotas fixas dos moradores. Sao so cinco, uma por tipo de gente, e cada pessoa faz a mesma todo dia:
 * 0 fica no posto o dia inteiro (rei, guardas); 1 madruga (padeiros e cozinheiros); 2 atende no balcao; 3 trabalha no campo;
 * 5 e de quem nao tem oficio: loja, praca, casa.
 */
final class Dia {
    static final int DORMIR = 0;
    static final int MESA = 1;
    static final int POSTO = 2;
    /** Daqui em diante e um dos passeios: 3 e 4 sao lojas, 5 a praca, 6 a rua de casa. */
    static final int PASSEIO = 3;
    /** Fora da rota: doente, no hospital ou no posto de saude. */
    static final int MEDICO = 20;

    /** Pares de hora e o que faz a partir dela. */
    private static final double[][] ROTAS = {
        {0, POSTO},
        {0, DORMIR, 4, POSTO, 13, MESA, 14, POSTO, 19, MESA, 21, DORMIR},
        {0, DORMIR, 6, MESA, 7, POSTO, 12, MESA, 13, POSTO, 20.5, MESA, 22, DORMIR},
        {0, DORMIR, 5, MESA, 6, POSTO, 12, MESA, 13, POSTO, 17.5, 3, 19, MESA, 21, DORMIR},
        {0, POSTO},
        {0, DORMIR, 6, MESA, 7.5, 3, 9.5, 5, 12, MESA, 13.5, 6, 15, 4, 17, 5, 19, MESA, 21.5, DORMIR}};
    /** Cada um sai ate meia hora depois do outro, para a rua nao encher de uma vez. */
    private static final int ATRASO = 30;

    private Dia() {}

    static int agora(int rota, int pessoa, long tempo) {
        Data d = Data.de(tempo);
        double h = d.hora() + d.minuto() / 60.0 - Math.floorMod(pessoa * 37, ATRASO) / 60.0;
        double[] r = ROTAS[rota];
        int faz = (int) r[1];
        for (int i = 0; i < r.length; i += 2) if (h >= r[i]) faz = (int) r[i + 1];
        return faz;
    }
}
