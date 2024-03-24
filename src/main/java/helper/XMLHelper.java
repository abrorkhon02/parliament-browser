package helper;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Hilfsklasse zum Parsen der XML-Daten.
 * @author Noah Stein
 */
public class XMLHelper {

    /**
     * Ermittelt den Wert eines bestimmten Tags eines XML-Elements
     *
     * @param tag Der Name des gewünschten Tags
     * @param element Das Element, welches den Tag besitzt
     * @return Es wird der Textinhalt des Tags zurückgegeben, falls vorhanden
     * @author Noah Stein
     */
    public static String getTagValue(String tag, Element element) {
        NodeList nodes = element.getElementsByTagName(tag);
        if (nodes.getLength() > 0) {
            Node node = nodes.item(0);
            if (node != null) {
                return node.getTextContent();
            }
        }
        return "";
    }
}
