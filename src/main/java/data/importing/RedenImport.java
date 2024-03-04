package data.importing;

import data.impl.AbgeordnetenImpl;
import data.impl.RedeImpl;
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
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Wie für den Abgeordneten Import auch habe ich diese Methode fast 1 zu 1 aus dem alten Projekt übernommen. Die
 * einzigen beiden Unterschiede sind, dass bei dem Import nicht nur die "p" Elemente, sondern auch die "Kommentar"
 * Elemente ausgelesen werden und dass die Liste mit Reden am Ende nach Datum sortiert wird.
 */
public class RedenImport {
    public List<RedeImpl> importReden(List<String> urlList) throws ParserConfigurationException, IOException, SAXException, ParseException {

        List<RedeImpl> redenList = new ArrayList<>();

//        Path directoryStammdaten = Paths.get("./src/main/resources/Bundestagsreden20/");

        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setValidating(false);
        dbf.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        DocumentBuilder db = dbf.newDocumentBuilder();
        for (String xmlUrl : urlList) {
            URL url = new URL(xmlUrl);
            try (InputStream inputStream = url.openStream()) {
                org.w3c.dom.Document doc = db.parse(inputStream);
                doc.getDocumentElement().normalize();

                Node dateNode = doc.getElementsByTagName("datum").item(0);

                SimpleDateFormat date = new SimpleDateFormat("dd.MM.yyyy");
                String datumString = dateNode.getAttributes().getNamedItem("date").getFirstChild().getTextContent();
                java.util.Date parsedDate = date.parse(datumString);
                java.sql.Date sqlDate = new java.sql.Date(parsedDate.getTime());

                NodeList redeNodes = doc.getElementsByTagName("rede");
                for (int i = 0; i < redeNodes.getLength(); i++) {
                    Element redeElement = (Element) redeNodes.item(i);
                    AbgeordnetenImpl abgeordneter = null;

                    NodeList rednerNodes = redeElement.getElementsByTagName("redner");
                    if (rednerNodes.getLength() > 0) {
                        Element rednerElement = (Element) rednerNodes.item(0);
                        String rednerID = rednerElement.getAttribute("id");

                        Map<Object, AbgeordnetenImpl> abgeordneteMap = AbgeordnetenImport.abgeordneteMap;
                        abgeordneter = abgeordneteMap.get(rednerID);
                    }

                    NodeList childNodes = redeElement.getChildNodes();
                    StringBuilder redeTextBuilder = new StringBuilder();
                    Set<String> kommentareSet = new HashSet<>();

                    for (int j = 0; j < childNodes.getLength(); j++) {
                        Node childNode = childNodes.item(j);

                        if (childNode.getNodeType() == Node.ELEMENT_NODE) {
                            Element childElement = (Element) childNode;

                            if ("p".equals(childElement.getTagName())) {
                                redeTextBuilder.append(childElement.getTextContent().trim()).append(" ");
                            } else if ("kommentar".equals(childElement.getTagName())) {
                                kommentareSet.add(childElement.getTextContent().trim());
                            }
                        }
                    }

                    if (abgeordneter != null) {
                        String redeText = redeTextBuilder.toString();
//                        RedeImpl(String id, String text, Object rednerId, SitzungImpl sitzung, Date datum) //required
//                        RedeImpl rede = new RedeImpl(abgeordneter, sqlDate, redeText, kommentareSet); //Origin from Noah4
                        RedeImpl rede = new RedeImpl("ID", redeText, "1234", null, sqlDate);
                        redenList.add(rede);
                    }
                    else {//meine Änderung------------------------------------------------------------else Fall
                        String redeText = redeTextBuilder.toString();
                        RedeImpl rede = new RedeImpl("ID", redeText, "1234", null, sqlDate);
                        redenList.add(rede);
                    }
                }
            }
        }
        redenList.sort(Comparator.comparing(RedeImpl::getDatum));
        return redenList;
    }
}
