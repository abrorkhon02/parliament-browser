package implementations;

import interfaces.RedeInterface;
import org.apache.uima.UIMAException;
import org.apache.uima.fit.factory.JCasFactory;
import org.apache.uima.jcas.JCas;
import org.bson.Document;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RedeImpl implements RedeInterface {

    private Object id;
    private String text;
    private Object rednerId;
    private SitzungImpl sitzung;
    private Date datum;

    public RedeImpl(Object id, String text, Object rednerId, SitzungImpl sitzung, Date datum){

        this.id = id;
        this.text = text;
        this.rednerId = rednerId;
        this.sitzung = sitzung;
        this.datum = datum;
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
    public Object getId() {
        return id;
    }

    @Override
    public String getText() {
        return text;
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
}
