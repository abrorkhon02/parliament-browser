package data.impl;

import data.api.KommentarInterface;

import org.bson.Document;

/**
 * Implementation of Kommentar
 * @author Noah Stein
 * @author Marius Kurth
 */

public class KommentarImpl implements KommentarInterface {
    //attributes
    private String id = "";
    private String text = "";
    private String rednerId = "";
    private String redeID = "";

    //constructor
    /**
     * Constructs an object for KommentarImpl from a Document object.
     *
     * @param doc The Document object containing the infos.
     */
    public KommentarImpl(Document doc) {
        this.id = doc.getString("ID");
        this.text = doc.getString("Text");
        this.rednerId = doc.getString("RednerId");
        this.redeID = doc.getString("RedeId");
    }
    /**
     * Constructs an object for KommentarImpl from parsing.
     *
     * @param sText    The text of the comment.
     * @param sRedeId  The ID of the speech containing this comment.
     * @param sRednerId The ID of the speaker who gave the speech.
     */
    public KommentarImpl(String sText, String sRedeId, String sRednerId) {
        this.text = sText;
        this.redeID = sRedeId;
        this.rednerId = sRednerId;

    }

    /**
     * Konstruktor für die Datenübertragung aus der DB
     */
    public KommentarImpl() {

    }
    //methods
    /**
     * Creates and returns a Document object with the information of this Kommentar
     *
     * @return A Document object containing the info of the comment.
     */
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

    public void setText(String text) {
        this.text = text;
    }

    public void setRednerId(String rednerId) {
        this.rednerId = rednerId;
    }

    public void setRedeID(String redeID) {
        this.redeID = redeID;
    }
}
