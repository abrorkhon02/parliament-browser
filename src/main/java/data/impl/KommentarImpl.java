package data.impl;

import data.api.KommentarInterface;

public class KommentarImpl implements KommentarInterface {

    private String id;
    private String text;
    private String rednerId;
    private String redeID;

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getText() {
        return text;
    }

    @Override
    public String getRednerId() {
        return rednerId;
    }

    @Override
    public String getRedeId() {
        return redeID;
    }
}
