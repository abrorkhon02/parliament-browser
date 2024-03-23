package data.impl;

import data.api.RedeInterface;
import org.apache.uima.UIMAException;
import org.apache.uima.fit.factory.JCasFactory;
import org.apache.uima.jcas.JCas;
import org.bson.Document;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Implementation of Rede
 * @author Noah Stein
 * @author Marius Kurth
 */
public class RedeImpl implements RedeInterface {

    private String id = "";
    private String text = "";
    private String textWithComments ="";
    private String rednerId = "";
    private SitzungImpl sitzung = null;
    private Date datum = null;
    private TagesordnungspunktImpl pTagesordnungspunkt = null;
    private List<KommentarImpl> pKommentare = new ArrayList<>(0);
    private List<Map<String, Object>> parsedRedeWithSentiment = new ArrayList();
    private String sTotalSentiment = "";

    /**
     * Primärkonstruktor für die Reden
     *
     * @param id Id der Rede.
     * @param text Text der Rede.
     * @param rednerId Id des Redners.
     * @param sitzung Siztung der Rede.
     * @param datum Date der Rede.
     * @param pKommentare List of comments der Rede.
     * @author Noah Stein
     */
    public RedeImpl(String id, String text, String textWithComments, String rednerId, SitzungImpl sitzung, Date datum,
                    List<KommentarImpl> pKommentare){
        this.id = id;
        this.text = text;
        this.textWithComments = textWithComments;
        this.rednerId = rednerId;
        this.sitzung = sitzung;
        this.datum = datum;
        this.pKommentare = pKommentare;
    }

    /**
     * Konstruktor für doc nach Instanz
     *
     * @param doc mit den Daten der Rede.
     * @author Noah Stein
     */
    public RedeImpl(Document doc) {
        this.id = doc.getString("ID");
        this.text = doc.getString("Text");
        this.rednerId = doc.getString("RednerID");
        this.datum = doc.getDate("Datum");
        this.textWithComments = doc.getString("TextWithComments");
        this.sTotalSentiment = doc.getString("TotalSentiment");

        Document sitzungDoc = (Document) doc.get("Sitzung");
        this.sitzung = new SitzungImpl();
        this.sitzung.setiSitzungsnummer(doc.getInteger("sitzungsNr"));
        this.sitzung.setiWahlperiode(doc.getInteger("wahlPeriode"));

        List<String> kommentare = doc.getList("kommentare", String.class, new ArrayList<>());
        if (!kommentare.isEmpty()) {
            for (String kommentarText : kommentare) {
                KommentarImpl kommentar = new KommentarImpl();
                kommentar.setText(kommentarText);
                kommentar.setRedeID(this.id);
                kommentar.setRednerId(this.rednerId.toString());
                this.pKommentare.add(kommentar);
            }
        }
    }

    /**
     * toJCas konverter
     * @return JCas-Object.
     * @throws UIMAException
     * @author Noah Stein
     */
    public JCas toCAS() throws UIMAException {
        JCas jCas = JCasFactory.createJCas();
        jCas.setDocumentText(this.text);
        jCas.setDocumentLanguage("de");
        return jCas;
    }

    /**
     * toDoc Methode
     *
     * @return Document mit den Daten der Rede
     * @author Noah Stein
     */
    public Document toDoc() {
        List<String> kommentarDokument = new ArrayList<>(0);
        for (KommentarImpl k:getKommentare()) {
            kommentarDokument.add(k.getText());
        }
        Document redeDoc = new Document()
                .append("Datum", this.getDatum())
                .append("RednerID", this.getRednerId())
                .append("Text", this.getText())
                .append("TextWithComments", getTextWithComments())
                .append("ID", this.getId())
                .append("sitzungsnummer", getSitzung().getSitzungsnummer())
                .append("wahlperiode", getSitzung().getWahlperiode())
                .append("tagesordnungspunkt", getTagesordnungspunkt().getUniqueName())
                .append("kommentare", kommentarDokument);
        return redeDoc;
    }

    @Override
    public TagesordnungspunktImpl getTagesordnungspunkt() {
        return this.pTagesordnungspunkt;
    }

    @Override
    public void setTagesordnungspunkt(TagesordnungspunktImpl pTagesordnungspunkt) {
        this.pTagesordnungspunkt = pTagesordnungspunkt;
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
    public String getRednerId() {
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

    /**
     * Returns the total Sentiment for this speech
     * @return totalSentiment-String
     * @author Marius Kurth
     */
    public String getTotalSentiment(){
        return this.sTotalSentiment;
    }

    /**
     * Getter für parsedRede
     * @return die geparsde Rede
     */
    public List<Map<String, Object>> getParsedRedeWithSentiment() {
        return this.parsedRedeWithSentiment;
    }

    /**
     * Setter für parsedRede
     * @param parsedRede
     */
    public void setParsedRede(List<Map<String, Object>> parsedRede) {
        this.parsedRedeWithSentiment = parsedRede;
    }
}
