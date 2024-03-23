package data.importing;

import data.impl.AbgeordnetenImpl;
import helper.XMLHelper;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Importklasse für die Erstellung der Abgeordneteninstanzen anhand der Mdb Stammdaten
 * @author Noah Stein
 */
public class AbgeordnetenImport {

    public static Map<Object, AbgeordnetenImpl> abgeordneteMap = new HashMap<>();

    /**
     * Importiert dei Daten und erstellt dei Abgeordneten Instanzen
     *
     * @return Set mit den Abgeordneten
     * @throws IOException ist nötig hier
     * @author Noah Stein
     */
    public Set<AbgeordnetenImpl> importAbgeordnete() throws Exception {

        Set<AbgeordnetenImpl> abgeordnetenSet = new HashSet<>();

        Path directoryStammdaten = Paths.get("./src/main/resources/abgeordneten_stammdaten/MdB-Stammdaten/");

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(directoryStammdaten, "*xml")) {
            for (Path file : stream) {

                DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
                dbf.setValidating(false);
                dbf.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
                DocumentBuilder db = dbf.newDocumentBuilder();
                Document doc = db.parse(file.toFile());
                doc.getDocumentElement().normalize();
                NodeList abgeordneteNodes = doc.getElementsByTagName("MDB");

                for (int i = 0; i < abgeordneteNodes.getLength(); i++) {
                    Element abgeordneterElement = (Element) abgeordneteNodes.item(i);

                    String name = XMLHelper.getTagValue("NACHNAME", abgeordneterElement);
                    String vorname = XMLHelper.getTagValue("VORNAME", abgeordneterElement);
                    String ortszusatz = XMLHelper.getTagValue("ORTSZUSATZ", abgeordneterElement);
                    String adelssuffix = XMLHelper.getTagValue("ADEL", abgeordneterElement);
                    String anrede = XMLHelper.getTagValue("ANREDE_TITEL", abgeordneterElement);
                    String akadTitel = XMLHelper.getTagValue("AKAD_TITEL", abgeordneterElement);
                    String geburtsOrt = XMLHelper.getTagValue("GEBURTSORT", abgeordneterElement);
                    String sterbeDatumString = XMLHelper.getTagValue("STERBEDATUM", abgeordneterElement);
                    String geburtsDatumString = XMLHelper.getTagValue("GEBURTSDATUM", abgeordneterElement);
                    String religion = XMLHelper.getTagValue("RELIGION", abgeordneterElement);
                    String beruf = XMLHelper.getTagValue("BERUF", abgeordneterElement);
                    String vita = XMLHelper.getTagValue("VITA_KURZ", abgeordneterElement);
                    String ID = XMLHelper.getTagValue("ID", abgeordneterElement);
                    String parteiName = XMLHelper.getTagValue("PARTEI_KURZ", abgeordneterElement);

                    String stringGeschlecht = XMLHelper.getTagValue("GESCHLECHT", abgeordneterElement)
                            .toUpperCase();
                    stringGeschlecht =stringGeschlecht.replace("Ä", "AE");

                    SimpleDateFormat date= new SimpleDateFormat("dd.MM.yyyy");
                    Date geburtsDatum;
                    java.util.Date tempGeburtsDatum = date.parse(geburtsDatumString);
                    geburtsDatum = new Date(tempGeburtsDatum.getTime());

                    Date sterbeDatum = null;
                    if (!sterbeDatumString.isEmpty()) {
                        java.util.Date tempSterbeDatum = date.parse(sterbeDatumString);
                        sterbeDatum = new Date(tempSterbeDatum.getTime());
                    }

                    List<Integer> wahlperioden = new ArrayList<>();
                    NodeList wahlperiodenNodes = abgeordneterElement.getElementsByTagName("WAHLPERIODE");
                    for (int j = 0; j < wahlperiodenNodes.getLength(); j++) {
                        Element wahlperiodenElement = (Element) wahlperiodenNodes.item(j);
                        String wahlperiodeNummerString = XMLHelper.getTagValue("WP", wahlperiodenElement);
                        if (!wahlperiodeNummerString.isEmpty()) {
                            wahlperioden.add(Integer.parseInt(wahlperiodeNummerString));
                        }
                    }

                    AbgeordnetenImpl abgeordneter = new AbgeordnetenImpl(name, vorname, ortszusatz,
                            adelssuffix, anrede, akadTitel, geburtsDatum, geburtsOrt, sterbeDatum, stringGeschlecht,
                            religion, beruf, vita, ID, parteiName, wahlperioden);

                    abgeordnetenSet.add(abgeordneter);
                    abgeordneteMap.put(ID, abgeordneter);
                }
            }

        } catch (ParserConfigurationException | SAXException | ParseException e) {
            throw new RuntimeException(e);
        }
        abgeordnetenBilderMatchen(abgeordnetenSet);

        return abgeordnetenSet;
    }

    /**
     * weißt den importierten Abgeordneten die gescrapten Bilder zu
     *
     * @param abgeordnetenSet importierte abgeordnete
     * @throws Exception Wenn ein Fehler auftritt
     * @author Noah Stein
     */
    public void abgeordnetenBilderMatchen(Set<AbgeordnetenImpl> abgeordnetenSet) throws Exception {
        for (AbgeordnetenImpl abgeordneter : abgeordnetenSet) {
            List<org.bson.Document> bilderListe = BildScraper.bundestagPictureLinkScraper(abgeordneter.getName(), abgeordneter.getVorname());
            abgeordneter.setBilder(bilderListe);
        }
    }
}
