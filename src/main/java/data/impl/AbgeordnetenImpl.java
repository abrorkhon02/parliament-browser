package data.impl;

import data.api.AbgeordneterInterface;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import org.bson.Document;
import org.texttechnologylab.project.data.Fraktion;

import javax.print.Doc;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.*;

public class AbgeordnetenImpl implements AbgeordneterInterface {

    private String name;
    private String vorname;
    private String ortszusatz;
    private String adelssuffix;
    private String akadTitel;
    private String anrede;
    private java.util.Date geburtsDatum;
    private String geburtsOrt;
    private java.util.Date sterbeDatum = null;
    private String geschlecht;
    private String religion;
    private String beruf;
    private String vita;
    private String Id;
    private String partei;
    private Set<Fraktion> fraktionen;
    private Set<RedeImpl> reden;
    private List<Integer> wahlperioden;
    private List<Document> bilder;

    public AbgeordnetenImpl(String name, String vorname, String ortszusatz, String adelssuffix, String anrede,
                                  String akadTitel, java.sql.Date geburtsDatum, String geburtsOrt, java.sql.Date sterbeDatum,
                                  String geschlecht, String religion, String beruf, String vita, String ID,
                                  String partei, List<Integer> wahlperioden) {
        this.name = name;
        this.vorname = vorname;
        this.ortszusatz = ortszusatz;
        this.adelssuffix = adelssuffix;
        this.anrede = anrede;
        this.akadTitel = akadTitel;
        this.geburtsDatum = geburtsDatum;
        this.geburtsOrt = geburtsOrt;
        this.sterbeDatum = sterbeDatum;
        this.geschlecht = geschlecht;
        this.religion = religion;
        this.beruf = beruf;
        this.vita = vita;
        this.Id = ID;
        this.partei = partei;
        this.wahlperioden = wahlperioden;
        this.fraktionen = new HashSet<>();
        this.reden = new HashSet<>();
        this.bilder = new ArrayList<>();
    }


    public AbgeordnetenImpl(Document doc) {
        this.name = doc.getString("Name");
        this.vorname = doc.getString("Vorname");
        this.ortszusatz = doc.getString("Ortszusatz");
        this.adelssuffix = doc.getString("Adelssuffix");
        this.anrede = doc.getString("Anrede");
        this.akadTitel = doc.getString("AkadTitel");
        this.geburtsDatum = doc.getDate("GeburtsDatum");
        this.geburtsOrt = doc.getString("GeburtsOrt");
        this.sterbeDatum = doc.getDate("Sterbedatum");
        this.geschlecht = doc.getString("Geschlecht");
        this.religion = doc.getString("Religion");
        this.beruf = doc.getString("Beruf");
        this.vita = doc.getString("Vita");
        this.Id = doc.getString("ID");
        this.partei = doc.getString("Partei");
        try {
            setBilder(doc.getList("Bilder", Document.class));
        } catch (Exception e) {
            setBilder(null);
        }

    }

    public Document toDoc() {
        Document abgeordneterDoc = new Document()
                .append("Name", this.getName())
                .append("Vorname", this.getVorname())
                .append("Ortszusatz", this.getOrtszusatz())
                .append("Adelssuffix", this.getAdelssuffix())
                .append("AkadTitel", this.getAkadTitel())
                .append("Anrede", this.getAnrede())
                .append("Geburtsdatum", this.getGeburtsDatum())
                .append("Geburtsort", this.getGeburtsOrt())
                .append("Sterbedatum", this.getSterbeDatum())
                .append("Geschlecht", this.getGeschlecht())
                .append("Religion", this.getReligion())
                .append("Beruf", this.getBeruf())
                .append("Vita", this.getVita())
                .append("ID", this.getId())
                .append("Partei", this.getPartei())
                .append("Fraktionen", this.getFraktionen())
                .append("Wahlperioden", this.getWahlperioden());

        List<Date> redenDatum = new ArrayList<>();
        for (RedeImpl rede : this.getReden()) {
            redenDatum.add(rede.getDatum());
        }

        if (this.getBilder() != null && !this.getBilder().isEmpty()) {
            abgeordneterDoc.append("Bilder", this.getBilder());
        } else {
            abgeordneterDoc.append("Bilder", Collections.emptyList());
        }

        abgeordneterDoc.append("Reden", redenDatum);

        return abgeordneterDoc;
    }


    public String getName() {
        return name;
    }


    public void setName(String name) {
        this.name = name;
    }


    public String getVorname() {
        return vorname;
    }


    public void setVorname(String vorname) {
        this.vorname = vorname;
    }


    public String getOrtszusatz() {
        return ortszusatz;
    }


    public void setOrtszusatz(String ortszusatz) {
        this.ortszusatz = ortszusatz;
    }


    public String getAdelssuffix() {
        return adelssuffix;
    }


    public void setAdelssuffix(String adelssuffix) {
        this.adelssuffix = adelssuffix;
    }


    public String getAnrede() {
        return anrede;
    }


    public void setAnrede(String anrede) {
        this.anrede = anrede;
    }


    public String getAkadTitel() {
        return akadTitel;
    }


    public void setAkadTitel(String akadTitel) {
        this.akadTitel = akadTitel;
    }


    public java.sql.Date getGeburtsDatum() {
        return (java.sql.Date) geburtsDatum;
    }


    public void setGeburtsDatum(java.sql.Date geburtsDatum) {
        this.geburtsDatum = geburtsDatum;
    }


    public String getGeburtsOrt() {
        return geburtsOrt;
    }


    public void setGeburtsOrt(String geburtsOrt) {
        this.geburtsOrt = geburtsOrt;
    }


    public java.sql.Date getSterbeDatum() {
        return (java.sql.Date) sterbeDatum;
    }


    public void setSterbeDatum(java.sql.Date sterbeDatum) {
        this.sterbeDatum = sterbeDatum;
    }


    public String getGeschlecht() {
        return geschlecht;
    }


    public void setGeschlecht(String geschlecht) {
        this.geschlecht = geschlecht;
    }


    public String getReligion() {
        return religion;
    }


    public void setReligion(String religion) {
        this.religion = religion;
    }


    public String getBeruf() {
        return beruf;
    }


    public void setBeruf(String beruf) {
        this.beruf = beruf;
    }


    public String getVita() {
        return vita;
    }


    public void setVita(String vita) {
        this.vita = vita;
    }


    public String getId() {
        return Id;
    }


    public void setId(String ID) {
        this.Id = ID;
    }


    public String getPartei() {
        return partei;
    }


    public void setPartei(String partei) {
        this.partei = partei;
    }


    public Set<Fraktion> getFraktionen() {
        return fraktionen;
    }


    public void addFraktion(Fraktion fraktion) {
        this.fraktionen.add(fraktion);
    }


    public Set<RedeImpl> getReden() {
        return reden;
    }


    public void addRede(RedeImpl rede) {
        this.reden.add(rede);
    }


    public List<Integer> getWahlperioden() {
        return wahlperioden;
    }


    public List<Document> getBilder() {
        return bilder;
    }


    public void setBilder(List<Document> bilder) {
        this.bilder = bilder;
    }


    /**
     * Finds and returns the URL of the Picture-document with the highest priority from this instance.
     *
     * @return           The URL (as a String) of the document with the highest priority,
     *                   or an empty string if there are no picuters.
     */
    public String getHighestPriorityUrl() {
        String highestPriorityUrl = "notAvailable";
        int highestPriority = 0;
        List<Document> documents = this.getBilder();
        for (Document document : documents) {
            int currentPriority = document.getInteger("priority");
            if (currentPriority >= highestPriority) {
                highestPriority = currentPriority;
                highestPriorityUrl = document.getString("url");
            }
        }
        return highestPriorityUrl;
    }

    /**
     * Generates a LaTeX-formatted representation of the speaker and writes it to a file.
     *
     * @return Writer a FileWriter instance pointing to the generated LaTeX file.
     */
    public void toTex() throws IOException, TemplateException {
        Map<String, Object> abgeordneterExportData = new HashMap<>();
        abgeordneterExportData.put("name", this.getName());
        abgeordneterExportData.put("vorname", this.getVorname());
        abgeordneterExportData.put("id", this.getId());
        abgeordneterExportData.put("bildUrl", this.getHighestPriorityUrl());

        Configuration cf = Configuration.getDefaultConfiguration();
        cf.setDirectoryForTemplateLoading(new File("src/main/resources/templates/"));
        Template templateSpeaker = cf.getTemplate("abgeordneterLatexExport.ftl");

        Writer outputAbgeordneter = new FileWriter(new File("src/main/resources/templates/output","outputAbgeordneter.tex"));
        templateSpeaker.process(abgeordneterExportData, outputAbgeordneter);
        outputAbgeordneter.flush();
    }


}
