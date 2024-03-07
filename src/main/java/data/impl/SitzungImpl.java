package data.impl;

import data.api.SitzungInterface;

import java.sql.Time;
import java.util.Date;

/**
 * Implementation of Sitzung
 * @author Noah Stein
 * @author Marius Kurth
 */

public class SitzungImpl implements SitzungInterface {
    //attributes
    private Date pDate;
    private Integer iSitzungsnummer;
    private Integer iWahlperiode;
    private Time pSitzungStart;
    private Time pSitzungEnde;

    //Constructor
    /**
     * Constructor for SitzungImpl
     * @param pDate
     * @param iSitzungsnummer
     * @param iWahlperiode
     * @param pSitzungStart
     * @param pSitzungEnde
     */
    public SitzungImpl(java.sql.Date pDate, int iSitzungsnummer, int iWahlperiode, Time pSitzungStart, Time pSitzungEnde) {
        this.pDate = pDate;
        this.iSitzungsnummer = iSitzungsnummer;
        this.iWahlperiode = iWahlperiode;
        this.pSitzungStart = pSitzungStart;
        this.pSitzungEnde = pSitzungEnde;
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
}
