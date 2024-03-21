package data.impl;

import data.api.TagesordnungspunktInterface;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of Tagesordnungspunkt
 * @author Noah Stein
 * @author Marius Kurth
 */

public class TagesordnungspunktImpl implements TagesordnungspunktInterface {
    //attributes
    private Integer nummer = 0;
    private String eintrag = "";
    private List<RedeImpl> pRedeListe = new ArrayList<>(0);
    private SitzungImpl pSitzung = null;
    private String sUniqueName = "";

    //Constructor
    /**
     * Constructor for TagesordnungspunktImpl
     * @param eintrag
     * @param redeListe
     * @param pSitzung
     * @param sUniqueName
     *
     */
    public TagesordnungspunktImpl(String eintrag, List<RedeImpl> redeListe, SitzungImpl pSitzung, String sUniqueName) {
        this.eintrag = eintrag;
        this.pRedeListe = redeListe;
        this.sUniqueName = sUniqueName;
        this.pSitzung = pSitzung;
    }

    //methods
    /**
     * Creates and returns a Document object with the information of this Tagesordnungspunkt.
     *
     * @return A Document object containing the info of the Tagesordnungspunkt.
     */
    public Document toDoc() {
        List<String> redenDokument = new ArrayList<>(0);
        for (RedeImpl r:getSpeeches()) {
            redenDokument.add(r.getId());
        }
        Document tagesordnungspunktDoc = new Document()
                .append("uniqueID", this.getUniqueName())
                .append("eintrag", this.getEintrag())
                .append("sitzungsnummer", getSitzung().getSitzungsnummer())
                .append("wahlperiode", getSitzung().getWahlperiode())
                .append("reden", redenDokument);
        return tagesordnungspunktDoc;
    }
    @Override
    public Integer getNummer() {
        return nummer;
    }

    @Override
    public String getEintrag() {
        return eintrag;
    }

    @Override
    public SitzungImpl getSitzung() {
        return this.pSitzung;
    }

    @Override
    public String getUniqueName() {
        return this.sUniqueName;
    }

    @Override
    public List<RedeImpl> getSpeeches() {
        return this.pRedeListe;
    }

    @Override
    public void setNummer(Integer nummer) {
        this.nummer = nummer;
    }

    @Override
    public void setEintrag(String eintrag) {
        this.eintrag = eintrag;
    }
}
