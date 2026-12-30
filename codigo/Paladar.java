// Copyright (c) 2026 Equipe Quinze Coroas. Todos os direitos reservados.
// Trecho para leitura. Copiar, modificar, usar ou redistribuir so com autorizacao por escrito. Veja LICENSE.

package br.reino.rpg.vida;

import br.reino.rpg.Config;
import br.reino.rpg.dados.Dados;
import br.reino.rpg.dados.DadosProvider;
import br.reino.rpg.dados.Progresso;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/** Quem come sempre o mesmo prato enjoa e ele passa a sustentar metade; quem varia fica satisfeito por mais tempo. */
public final class Paladar {
    /** Quantos pratos a boca lembra, a partir de quantas vezes o mesmo enjoa e quantos diferentes agradam. */
    public static final int LEMBRA = 6;
    public static final int ENJOA = 3;
    public static final int VARIA = 5;
    private static final float AGRADO = 2;

    private Paladar() {}

    /** O prato ja foi comido e a fome ja subiu. Diz quantas vezes ele estava entre os ultimos. */
    static int comeu(ServerPlayer p, ItemStack s) {
        FoodProperties f = s.getFoodProperties(p);
        if (f == null || !Config.PALADAR.get()) return 0;
        Dados d = DadosProvider.de(p);
        String nome = String.valueOf(ForgeRegistries.ITEMS.getKey(s.getItem()));
        List<String> l = new ArrayList<>(d.pratos.isEmpty() ? List.of() : List.of(d.pratos.split("\n")));
        int vezes = (int) l.stream().filter(nome::equals).count();
        l.add(nome);
        while (l.size() > LEMBRA) l.remove(0);
        d.pratos = String.join("\n", l);
        FoodData fome = p.getFoodData();
        if (vezes >= ENJOA) {
            // tira metade do que ele deu, sem nunca deixar pior do que antes de comer
            int tira = f.getNutrition() / 2;
            fome.setFoodLevel(Math.max(1, fome.getFoodLevel() - tira));
            fome.setSaturation(Math.min(fome.getFoodLevel(), Math.max(0, fome.getSaturationLevel() - f.getNutrition() * f.getSaturationModifier())));
            if (vezes == ENJOA) Progresso.aviso(p, "recado", "Você enjoou disso", "Sempre " + s.getHoverName().getString() + "? Coma outra coisa: assim ele sustenta metade", 0);
        } else if (l.stream().distinct().count() >= VARIA) fome.setSaturation(Math.min(fome.getFoodLevel(), fome.getSaturationLevel() + AGRADO));
        return vezes;
    }
}
