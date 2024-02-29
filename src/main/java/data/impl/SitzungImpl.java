package data.impl;

import data.api.SitzungInterface;
import java.util.Date;

public class SitzungImpl implements SitzungInterface {

    private Date datum;
    private Integer sitzungsnummer;
    private Date sitzungsstart;
    private Date sitzungsende;

    @Override
    public Date getDate() {
        return datum;
    }

    @Override
    public Integer getSitzungsnummer() {
        return sitzungsnummer;
    }

    @Override
    public Date getSitzungsstart() {
        return sitzungsstart;
    }

    @Override
    public Date getSitzungsende() {
        return sitzungsende;
    }
}
