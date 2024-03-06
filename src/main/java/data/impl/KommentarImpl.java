package data.impl;

import data.api.KommentarInterface;

import org.bson.Document;

import java.util.Date;

public class KommentarImpl implements KommentarInterface {

    private String id;
    private String text;
    private String rednerId;
    private String redeID;

    public KommentarImpl(Document doc) {
        this.id = doc.getString("ID");
        this.text = doc.getString("Text");
        this.rednerId = doc.getString("RednerId");
        this.redeID = doc.getString("RedeId");
    }

    public KommentarImpl(String sText, String sRedeId, String sRednerId) {
        this.text = sText;
        this.redeID = sRedeId;
        this.rednerId = sRednerId;

    }

    public Document toDoc() {
        Document kommentarDoc = new Document()
                .append("RednerID", this.getRednerId())
                .append("Text", this.getText())
                .append("ID", this.getId())
                .append("RedeId", this.getRedeId());
        return kommentarDoc;
    }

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
