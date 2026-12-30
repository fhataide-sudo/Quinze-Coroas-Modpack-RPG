// Copyright (c) 2026 Equipe Quinze Coroas. Todos os direitos reservados.
// Trecho para leitura. Copiar, modificar, usar ou redistribuir so com autorizacao por escrito. Veja LICENSE.

package br.reino.rpg.morador;

import br.reino.rpg.mundo.continente.Rotas;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Anda por um caminho pronto de {@link Rotas}: abre e fecha as portas, e se solta quando fica preso. */
final class Passos {
    /** Quanto o morador anda por tique, em blocos: o mesmo passo de quando ele esta perto. */
    private static final double PASSO = 0.103;
    static int presos;

    private final Morador m;
    private List<Vec3> caminho = List.of();
    private int i;
    private boolean ateOPonto;
    private int tempo;
    private Vec3 antes = Vec3.ZERO;
    private int parado;
    private BlockPos porta;

    Passos(Morador m) {
        this.m = m;
    }

    /** Comeca a ir ate o ponto; falso quando nao ha caminho. */
    boolean ir(int ate, double ritmo) {
        Rotas r = m.rotas();
        caminho = r.caminho(r.noPerto(m.getX(), m.getY(), m.getZ()), ate);
        i = 0;
        tempo = 0;
        parado = 0;
        ateOPonto = false;
        if (caminho.isEmpty()) return false;
        Vec3 a = caminho.get(0);
        ateOPonto = m.position().distanceToSqr(a) > 6;
        if (ateOPonto) m.getNavigation().moveTo(a.x, a.y, a.z, ritmo);
        return true;
    }

    /** Um tique de caminhada; verdadeiro quando chegou no fim. */
    boolean andar(double ritmo) {
        if (i >= caminho.size()) return true;
        Vec3 a = caminho.get(i);
        tempo++;
        if (ateOPonto) {
            if (m.position().distanceToSqr(a) < 2) {
                ateOPonto = false;
                m.getNavigation().stop();
            } else if (m.getNavigation().isDone() || tempo > 300) {
                ateOPonto = false;
                m.moveTo(a.x, a.y, a.z, m.getYRot(), 0);
                presos++;
            }
            return false;
        }
        double dx = a.x - m.getX();
        double dz = a.z - m.getZ();
        if (dx * dx + dz * dz < 0.07 && Math.abs(a.y - m.getY()) < 1.3) {
            parado = 0;
            return ++i >= caminho.size();
        }
        m.getMoveControl().setWantedPosition(a.x, a.y, a.z, ritmo);
        m.getLookControl().setLookAt(a.x, a.y + 1.5, a.z);
        if (tempo % 3 == 0) portas(dx, dz);
        if (tempo % 20 == 0) {
            if (m.position().distanceToSqr(antes) < 0.15) {
                if (++parado < 3) {
                    m.getJumpControl().jump();
                } else {
                    // preso numa quina ou em outra pessoa: segue do proximo canto
                    m.moveTo(a.x, a.y, a.z, m.getYRot(), 0);
                    parado = 0;
                    presos++;
                }
            }
            antes = m.position();
        }
        return false;
    }

    /** O mesmo caminho sem corpo nem parede, para quem ninguem esta vendo. */
    boolean deslizar() {
        double resta = PASSO;
        double x = m.getX();
        double y = m.getY();
        double z = m.getZ();
        float olha = m.getYRot();
        while (resta > 0 && i < caminho.size()) {
            Vec3 a = caminho.get(i);
            double dx = a.x - x;
            double dy = a.y - y;
            double dz = a.z - z;
            double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (d <= resta) {
                x = a.x;
                y = a.y;
                z = a.z;
                resta -= d;
                i++;
            } else {
                x += dx / d * resta;
                y += dy / d * resta;
                z += dz / d * resta;
                resta = 0;
                olha = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90;
            }
        }
        ateOPonto = false;
        m.moveTo(x, y, z, olha, 0);
        m.setYBodyRot(olha);
        m.setYHeadRot(olha);
        return i >= caminho.size();
    }

    private void portas(double dx, double dz) {
        double d = Math.max(0.01, Math.sqrt(dx * dx + dz * dz));
        for (int k = 0; k < 2; k++) {
            BlockPos p = BlockPos.containing(m.getX() + dx / d * k * 0.9, m.getY() + 0.3, m.getZ() + dz / d * k * 0.9);
            BlockState b = m.level().getBlockState(p);
            if (b.getBlock() instanceof DoorBlock t && !t.isOpen(b) && t.type().canOpenByHand()) {
                t.setOpen(m, m.level(), b, p, true);
                porta = p;
            }
        }
        if (porta != null && !porta.closerToCenterThan(m.position(), 2.2)) {
            BlockState b = m.level().getBlockState(porta);
            if (b.getBlock() instanceof DoorBlock t && t.isOpen(b)) t.setOpen(m, m.level(), b, porta, false);
            porta = null;
        }
    }
}
