// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
package tris;

import griglia.Griglia;
import java.util.ArrayList;
import java.util.List;

/**
 * Il computer che vince se può, altrimenti blocca. Fra le mosse valide sceglie, in quest'ordine:
 * 1. una mossa che vince la partita;
 * 2. se non c'è, una mossa che vince un tris piccolo;
 * 3. se non c'è, una mossa che blocca: una casella dove l'avversario, se ci giocasse lui,
 *    vincerebbe quel tris piccolo;
 * 4. se non c'è, una mossa valida qualunque.
 * Se a un passo le mosse buone sono più di una, ne sceglie una qualunque.
 */
public class VinceOBlocca implements Giocatore {

    @Override
    public Mossa scegli(UltimateTris partita) {
        List<Mossa> valide = mosseValide(partita);
        Segno mio = partita.getTurno();
        for (Mossa m : valide) {
            if (vincePartita(partita, m, mio)) return m;
        }
        for (Mossa m : valide) {
            if (vincePiccolo(partita, m, mio)) return m;
        }
        for (Mossa m : valide) {
            if (vincePiccolo(partita, m, mio.altro())) return m;   // blocca
        }
        return valide.get(0);
    }

    private List<Mossa> mosseValide(UltimateTris partita) {
        List<Mossa> valide = new ArrayList<>();
        for (int rg = 0; rg < 3; rg++) {
            for (int cg = 0; cg < 3; cg++) {
                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 3; c++) {
                        if (partita.isValida(rg, cg, r, c)) valide.add(new Mossa(rg, cg, r, c));
                    }
                }
            }
        }
        return valide;
    }

    /** Vero se, mettendo segno nella casella della mossa, segno farebbe tris in quel tris piccolo. */
    private boolean vincePiccolo(UltimateTris partita, Mossa m, Segno segno) {
        Griglia<Segno> copia = new Griglia<>(3, 3);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                Segno s = partita.get(m.rigaGrande(), m.colonnaGrande(), r, c);
                if (s != null) copia.metti(r, c, s);
            }
        }
        copia.metti(m.riga(), m.colonna(), segno);
        return copia.tris() == segno;
    }

    /** Vero se con quella mossa segno vincerebbe la partita. */
    private boolean vincePartita(UltimateTris partita, Mossa m, Segno segno) {
        if (!vincePiccolo(partita, m, segno)) return false;
        Griglia<Segno> vincitori = new Griglia<>(3, 3);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                Segno s = partita.getVincitore(r, c);
                if (s != null) vincitori.metti(r, c, s);
            }
        }
        vincitori.metti(m.rigaGrande(), m.colonnaGrande(), segno);
        return vincitori.tris() == segno;
    }
}
