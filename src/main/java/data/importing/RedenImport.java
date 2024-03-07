package data.importing;

import data.impl.KommentarImpl;
import data.impl.RedeImpl;
import data.impl.SitzungImpl;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.sql.Date;
import java.sql.Time;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Provides functionality to import speeches ("Reden") from a list of XML URLs.
 * This class parses the XML data and extracts relevant information, speech, comments and sitzungen, storing them into
 * RedeImpl, KommentarImpl, and SitzungImpl.
 * @author Marius Kurth
 */
public class RedenImport {

    private List<RedeImpl> redeList = new ArrayList<>(0);
    private List<KommentarImpl> kommentarList = new ArrayList<>(0);
    private List<SitzungImpl> sitzungList = new ArrayList<>(0);

    /**
     * Imports speeches from a list of URLs (with XML-data), parses them, and stores the extracted data into RedeImpl, KommentarImpl, and SitzungImpl.
     *
     *
     * @param urlList A list of XML URLs.
     * @throws ParserConfigurationException If a DocumentBuilder fails to be created with the specified configuration.
     * @throws IOException                  If an error occurs during network operations.
     * @throws SAXException                 If an error occurs during parsing.
     * @throws ParseException               If an error occurs via parsing dates or times.
     */
    public void importReden(List<String> urlList) throws ParserConfigurationException, IOException, SAXException, ParseException {

        List<RedeImpl> redenList = new ArrayList<>();
        List<SitzungImpl> sitzungenList = new ArrayList<>();
        List<KommentarImpl> globalKommentareList = new ArrayList<>();

        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setValidating(false);
        dbf.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        DocumentBuilder db = dbf.newDocumentBuilder();
        for (String xmlUrl : urlList) {
            URL url = new URL(xmlUrl);
            try (InputStream inputStream = url.openStream()) {
                org.w3c.dom.Document doc = db.parse(inputStream);
                doc.getDocumentElement().normalize();

                //-----------------------SitzungInfo------------------------------------------
                Node infoNode = doc.getElementsByTagName("dbtplenarprotokoll").item(0);
                Element sitzung = (Element) infoNode;
                int iWahlperiode = Integer.parseInt(sitzung.getAttribute("wahlperiode"));
//                System.out.println("Wahlperiode: " + iWahlperiode);
                int iSitzungNr = Integer.parseInt(sitzung.getAttribute("sitzung-nr"));
//                System.out.println("SitzungNr: " + iSitzungNr);
                System.out.println("Parse Sitzung: " + iSitzungNr + " aus Wahlperiode: " + iWahlperiode);
                java.sql.Date sqlDate = stringToSqlDate(sitzung.getAttribute("sitzung-datum"));
                java.sql.Time pStartUhrzeit = stringToSqlTime(sitzung.getAttribute("sitzung-start-uhrzeit"));
                java.sql.Time pEndeUhrzeit = stringToSqlTime(sitzung.getAttribute("sitzung-ende-uhrzeit"));
//                System.out.println("Datum: " + sqlDate);
//                System.out.println("StartUhrzeit: " + pStartUhrzeit);
//                System.out.println("EndUhrzeit: " + pEndeUhrzeit);

                SitzungImpl pSitzung = new SitzungImpl(sqlDate, iSitzungNr, iWahlperiode, pStartUhrzeit, pEndeUhrzeit);

                //-----------------------RedeNodes------------------------------------------
                NodeList redeNodes = doc.getElementsByTagName("rede");
                for (int i = 0; i < redeNodes.getLength(); i++) {
                    Element redeElement = (Element) redeNodes.item(i);
                    String sRedeId = redeElement.getAttribute("id");
                    String sRednerId = "";
                    List<KommentarImpl> localKommentareList = new ArrayList<>(0); //comments on this speech

                    NodeList rednerNodes = redeElement.getElementsByTagName("redner");
                    if (rednerNodes.getLength() > 0) {
                        Element rednerElement = (Element) rednerNodes.item(0);
                        sRednerId = rednerElement.getAttribute("id");
                    }

                    NodeList childNodes = redeElement.getChildNodes();
                    StringBuilder redeTextBuilder = new StringBuilder();
                    StringBuilder redeTextBuilderWithComments = new StringBuilder();
                    String sCurrentSpeaker = sRednerId;

                    for (int j = 0; j < childNodes.getLength(); j++) {
                        try {
                            Node childNode = childNodes.item(j);
                            //Check if current speaker is speaker of this speech
                            if (childNode.hasAttributes()){
                                if (childNode.getAttributes().getNamedItem("klasse").getTextContent().equals("redner")){
                                    Element elementNode = (Element) childNode;
                                    NodeList rednerNodes2 = elementNode.getElementsByTagName("redner");
                                    if (rednerNodes2.getLength() > 0) {
                                        Element rednerElement2 = (Element) rednerNodes2.item(0);
                                        sCurrentSpeaker = rednerElement2.getAttribute("id");
                                        continue;
                                    }
                                }
                            }
                            //Start Rest of Text Parsing-------------------------------------------------------------
                            if (childNode.getNodeType() == Node.ELEMENT_NODE) {
                                Element childElement = (Element) childNode;
                                if ("p".equals(childElement.getTagName())) {
                                    if (sCurrentSpeaker.equals(sRednerId)){
                                        redeTextBuilder.append(childElement.getTextContent().trim()).append(" ");
                                        redeTextBuilderWithComments.append(childElement.getTextContent().trim()).append(" ");
                                    }
                                    //-------Optionaler Fall, falls Reinrufen des Präsidenten berücksichtigt werden soll
//                                    else {
//                                        redeTextBuilder.append("<comment>");
//                                        redeTextBuilder.append(childElement.getTextContent().trim()).append(" ");
//                                        redeTextBuilder.append("</comment>");
//                                    }

                                } else if ("kommentar".equals(childElement.getTagName())) {
                                    KommentarImpl pKommentar = new KommentarImpl(childElement.getTextContent().trim(), sRedeId, sRednerId);
                                    localKommentareList.add(pKommentar);
                                    globalKommentareList.add(pKommentar);
                                    redeTextBuilderWithComments.append("<comment>" + pKommentar.getText() + "</comment>");
                                } else if ("name".equals(childElement.getTagName())) {
                                    sCurrentSpeaker = "notCurrentSpeaker";
                                }
                            }
                        }catch (Exception e){
//                            e.printStackTrace(); //Turn on for better debugging
                        }
                    }

                    String sRedeText = redeTextBuilder.toString();
                    String sRedeTextWithComments = redeTextBuilderWithComments.toString();
                    RedeImpl rede = new RedeImpl(sRedeId, sRedeText, sRedeTextWithComments, sRednerId, pSitzung, sqlDate, localKommentareList);
                    redenList.add(rede);

                }
                sitzungenList.add(pSitzung);
            }
        }
        redenList.sort(Comparator.comparing(RedeImpl::getDatum));
        setRedeList(redenList);
        setSitzungList(sitzungenList);
        setKommentarList(globalKommentareList);
    }

    /**
     * Returns a list of RedeImpl objects associated with this instance.
     *
     * @return the list of RedeImpl objects
     */
    public List<RedeImpl> getRedeList() {
        return this.redeList;
    }

    /**
     * Returns a list of KommentarImpl objects associated with this instance.
     *
     * @return the list of KommentarImpl objects
     */
    public List<KommentarImpl> getKommentarList() {
        return this.kommentarList;
    }

    /**
     * Returns a list of SitzungImpl objects associated with this instance.
     *
     * @return the list of SitzungImpl objects
     */
    public List<SitzungImpl> getSitzungList() {
        return this.sitzungList;
    }

    /**
     * Sets the list of RedeImpl objects associated with this instance.
     *
     * @param redeList the new list of RedeImpl objects
     */
    public void setRedeList(List<RedeImpl> redeList) {
        this.redeList = redeList;
    }

    /**
     * Sets the list of KommentarImpl objects associated with this instance.
     *
     * @param kommentarList the new list of KommentarImpl objects
     */
    public void setKommentarList(List<KommentarImpl> kommentarList) {
        this.kommentarList = kommentarList;
    }

    /**
     * Sets the list of SitzungImpl objects associated with this instance.
     *
     * @param sitzungList the new list of SitzungImpl objects
     */
    public void setSitzungList(List<SitzungImpl> sitzungList) {
        this.sitzungList = sitzungList;
    }

    /**
     * Helper Method to convert a String to a sql-date.
     * @param sDate
     * @return
     */
    public static java.sql.Date stringToSqlDate(String sDate) {
        java.sql.Date sqlDate = null;
        if(sDate.equals("")){
            return null;
        }
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd.MM.yyyy");
            sqlDate = new Date(inputFormat.parse(sDate).getTime());
        } catch (ParseException e) {
//            e.printStackTrace(); //Turn on for better debugging
        }
        return sqlDate;
    }
    /**
     * Helper Method to convert a String to a sql-time.
     * @param sTime
     * @return
     */
    public static Time stringToSqlTime(String sTime) {
        Time sqlTime = null;
        if(sTime.equals("")){
            return null;
        }
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("HH:mm");
            sqlTime = new Time(inputFormat.parse(sTime).getTime());
        } catch (ParseException e) {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("HH.mm");
                sqlTime = new Time(inputFormat.parse(sTime).getTime());
            } catch (ParseException ex) {
                throw new RuntimeException(ex);
            }
//            e.printStackTrace(); //Turn on for better debugging
        }
        return sqlTime;
    }
}
