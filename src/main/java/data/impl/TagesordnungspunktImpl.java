package data.impl;

import data.api.TagesordnungspunktInterface;

public class TagesordnungspunktImpl implements TagesordnungspunktInterface {

    private Integer nummer;
    private String eintrag;

    @Override
    public Integer getNummer() {
        return nummer;
    }

    @Override
    public String getEintrag() {
        return eintrag;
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
