package data.impl;

import data.api.RedeInterface;
import org.apache.uima.UIMAException;
import org.apache.uima.fit.factory.JCasFactory;
import org.apache.uima.jcas.JCas;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

public class RedeImpl implements RedeInterface {

    private String id = "";
    private String text = "";
    private String textWithComments ="";
    private Object rednerId = "";
    private SitzungImpl sitzung = null;
    private Date datum = null;
    private List<KommentarImpl> pKommentare = new ArrayList<>(0);

    public RedeImpl(String id, String text, String textWithComments, Object rednerId, SitzungImpl sitzung, Date datum,
                    List<KommentarImpl> pKommentare){
        this.id = id;
        this.text = text;
        this.textWithComments = textWithComments;
        this.rednerId = rednerId;
        this.sitzung = sitzung;
        this.datum = datum;
        this.pKommentare = pKommentare;
    }

    public RedeImpl(Document doc) {
        this.id = doc.getString("ID");
        this.text = doc.getString("Text");
        this.rednerId = doc.get("RednerID");
        /*
        Document sitzungDoc = (Document) doc.get("Sitzung");
        this.sitzung =
         */
        this.datum = doc.getDate("Datum");
    }

    public JCas toCAS() throws UIMAException {
        JCas jCas = JCasFactory.createJCas();
        jCas.setDocumentText(this.text);
        jCas.setDocumentLanguage("de");
        return jCas;
    }

    public Document toDoc() {
        Document redeDoc = new Document()
                .append("Datum", this.getDatum())
                .append("RednerID", this.getRednerId())
                .append("Text", this.getText())
                .append("ID", this.getId())
                .append("Sitzung", this.getSitzung());
        return redeDoc;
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
    public String getTextWithComments() {
        return this.textWithComments;
    }

    @Override
    public Object getRednerId() {
        return rednerId;
    }

    @Override
    public SitzungImpl getSitzung() {
        return sitzung;
    }

    @Override
    public Date getDatum() {
        return datum;
    }

    @Override
    public List<KommentarImpl> getKommentare() {
        return this.pKommentare;
    }
}
