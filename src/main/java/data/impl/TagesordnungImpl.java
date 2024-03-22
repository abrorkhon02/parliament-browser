package data.impl;

import data.api.TagesordnungInterface;
import org.bson.Document;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Implementierung der Tagesordnungen
 * @author Noah Stein
 */
public class TagesordnungImpl implements TagesordnungInterface {

    private List<TagesordnungspunktImpl> tagesordnungspunkte;
    private Date datum;

    /**
     * Konstruktor für die Tagesordnung
     *
     * @param datum Datum der Tagesordnung
     * @param tagesordnungspunkte Liste alle Tagesordnungspunkte, welche Teil der Tagesordnung sind
     * @author Noah Stein
     */
    public TagesordnungImpl(Date datum, List<TagesordnungspunktImpl> tagesordnungspunkte) {
        this.datum = datum;
        this.tagesordnungspunkte = tagesordnungspunkte;
    }

    /**
     * toDoc() Methode für die Tagesordnungen
     *
     * @return Document derTagesordnung
     * @author Noah Stein
     */
    public Document toDoc() {

        Document tagesordnungDoc = new Document()
                .append("Datum", this.getDate());

        List<Document> tagesordnungspunkteDoc = new ArrayList<>();
        for (TagesordnungspunktImpl tagesordnungspunkt : this.getTagesordnungspunkte()) {
            Document tagesordnungspunktDoc = new Document();
            tagesordnungspunktDoc.append("Nummer", tagesordnungspunkt.getNummer())
                    .append("Eintrag", tagesordnungspunkt.getEintrag());
            tagesordnungspunkteDoc.add(tagesordnungspunktDoc);
        }

        tagesordnungDoc.append("Tagesordnungspunkte", tagesordnungspunkteDoc);

        return tagesordnungDoc;
    }

    @Override
    public List<TagesordnungspunktImpl> getTagesordnungspunkte() {
        return tagesordnungspunkte;
    }

    @Override
    public Date getDate() {
        return datum;
    }
}
