package data.importing;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RedenScraper {
    /**
     * Scrapes a given URL for its XML files.
     * @param rawUrl URl without UTM-Parameters.
     * @return xmlLinkSet, which contains a Set of Strings wich lead to the xml files.
     * @throws Exception
     * @example use "https://www.bundestag.de/ajax/filterlist/de/services/opendata/866354-866354" and "https://www.bundestag.de/ajax/filterlist/de/services/opendata/543410-543410"
     */
    public static Set<String> bundestagXmlLinkScraper(String rawUrl) throws Exception {
        Document initialDoc = Jsoup.connect(rawUrl + "?limit=10&noFilterSet=true&offset=0").get();
        int dataHits = Integer.parseInt(initialDoc.select("body").first().child(0).attr("data-hits"));
        Set<String> xmlLinkSet = new HashSet<>(0);
        int offset = 0;
        while (offset < dataHits) {
            String fullUrl = rawUrl + "?limit=10&noFilterSet=true&offset=" + offset;
            Document doc = Jsoup.connect(fullUrl).get();
            Elements trRows = doc.select("table.bt-table-data tbody tr");
            for (Element row : trRows) {
//                //descritption part --- maybe useful to check if it already exists?
//                Element descriptionElement = row.selectFirst("div.bt-documents-description p strong");
//                String xmlDescription = "";
//                if (descriptionElement != null) {
//                    xmlDescription = descriptionElement.text().trim();
//                }
                //link part
                Element xmlLinkElement = row.selectFirst("a.bt-link-dokument");
                if (xmlLinkElement != null) {
                    String xmlUrl = xmlLinkElement.attr("href");
                    xmlLinkSet.add("https://www.bundestag.de" + xmlUrl);
                }
            }
            offset += 10; // Iterates through all offsets
        }
        return xmlLinkSet;
    }

//    public static Set<org.w3c.dom.Document> linkToDocSet(Set<String> linkSet) throws Exception {
//        Set<org.w3c.dom.Document> xmlSet = new HashSet<>(0);
//        for (String url : linkSet){
//            try {
//                URL fullUrl = new URL(url);
//                InputStream stream = fullUrl.openStream();
//                DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
//                DocumentBuilder db = dbf.newDocumentBuilder();
//                org.w3c.dom.Document dDoc = db.parse(stream);
//                dDoc.getDocumentElement().normalize();
//
//                xmlSet.add(dDoc);
//                stream.close();
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//        return xmlSet;
//    }
}
