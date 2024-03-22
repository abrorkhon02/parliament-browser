package data.impl;

import data.api.SitzungInterface;
import org.bson.Document;

import java.sql.Time;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of Sitzung
 * @author Noah Stein
 * @author Marius Kurth
 */

public class SitzungImpl implements SitzungInterface {
    //attributes
    private Date pDate = null;
    private Integer iSitzungsnummer = -1;
    private Integer iWahlperiode = -1;
    private Time pSitzungStart = null;
    private Time pSitzungEnde = null;
    private List<String> pTagesordnungenStringList = new ArrayList<>(0);
    private List<TagesordnungspunktImpl> tagesordnungspunktList = new ArrayList<>(0);

    //Constructor
    /**
     * Constructor for SitzungImpl
     * @param pDate
     * @param iSitzungsnummer
     * @param iWahlperiode
     * @param pSitzungStart
     * @param pSitzungEnde
     */
    public SitzungImpl(java.sql.Date pDate, int iSitzungsnummer, int iWahlperiode, Time pSitzungStart,
                       Time pSitzungEnde, List<TagesordnungspunktImpl> tagesordnungspunktList) {
        this.pDate = pDate;
        this.iSitzungsnummer = iSitzungsnummer;
        this.iWahlperiode = iWahlperiode;
        this.pSitzungStart = pSitzungStart;
        this.pSitzungEnde = pSitzungEnde;
        this.tagesordnungspunktList = tagesordnungspunktList;
    }

    /**
     * Secondary Constructor für die Konvertierung vom DB Doc
     */
    public SitzungImpl() {
    }

    /**
     * Constructs an object for SitzungImpl from a Document object.
     *
     * @param doc The Document object containing the infos.
     */
    public SitzungImpl(Document doc) {
        this.pDate = doc.getDate("date");
        this.iSitzungsnummer = doc.getInteger("sitzungsNr");
        this.iWahlperiode = doc.getInteger("wahlPeriode");
        this.pSitzungStart = new Time(doc.getDate("sitzungsStart").getTime());
        this.pSitzungEnde = new Time(doc.getDate("sitzungsEnde").getTime());
        this.pTagesordnungenStringList = doc.getList("tagesordnungspunkte", String.class);
    }

    //methods
    /**
     * Creates and returns a Document object with the information of this Sitzung
     *
     * @return A Document object containing the info of the Sitzung.
     */
    public Document toDoc() {
        List<String> tagesordnungspunktDokument = new ArrayList<>(0);
        for (TagesordnungspunktImpl t:getTagesordnungspunkte()) {
            tagesordnungspunktDokument.add(t.getUniqueName());
        }
        Document sitzungDoc = new Document()
                .append("date", getDate())
                .append("sitzungsNr", getSitzungsnummer())
                .append("wahlPeriode", getWahlperiode())
                .append("sitzungsStart", getSitzungsstart())
                .append("sitzungsEnde", getSitzungsende())
                .append("tagesordnungspunkte", tagesordnungspunktDokument);
        return sitzungDoc;
    }

    @Override
    public Date getDate() {
        return this.pDate;
    }

    @Override
    public Integer getWahlperiode() {
        return this.iWahlperiode;
    }

    @Override
    public Integer getSitzungsnummer() {
        return this.iSitzungsnummer;
    }

    @Override
    public Time getSitzungsstart() {
        return this.pSitzungStart;
    }

    @Override
    public Time getSitzungsende() {
        return this.pSitzungEnde;
    }

    @Override
    public List<TagesordnungspunktImpl> getTagesordnungspunkte() {
        return this.tagesordnungspunktList;
    }

    @Override
    public void setTagesordnungspunkte(List<TagesordnungspunktImpl> tagesordnungspunktList) {
        this.tagesordnungspunktList = tagesordnungspunktList;
    }

    /**
     * Setter für die Sitzungsnummer
     *
     * @param sitzungsnummer Sitzungsnummer
     */
    public void setiSitzungsnummer(Integer sitzungsnummer) {
        this.iSitzungsnummer = sitzungsnummer;
    }

    /**
     * Setter für die Wahlperiode
     *
     * @param wahlperiode Wahlperiode
     */
    public void setiWahlperiode(Integer wahlperiode) {
        this.iWahlperiode = wahlperiode;
    }

    /**
     * Gets the Tagesordnungen as a List of Strings.
     * @return A List of Strings for the Tagesordnungen.
     */
    public List<String> getpTagesordnungenStringList(){
        return this.pTagesordnungenStringList;
    }

    /**
     * Extracts the tagesordnungspunkte from a list of strings. And prepares the table of content
     * for latex export
     *
     * @return A List of strings representing tagesordnungspunkte.
     */
    public List<String> getTabeleOfContent(){
        return pTagesordnungenStringList.stream()
                .map(s -> s.substring(s.lastIndexOf("_") + 1))
                .collect(Collectors.toList());
    }
}
