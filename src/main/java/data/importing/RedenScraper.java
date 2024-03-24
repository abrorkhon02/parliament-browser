package data.importing;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class RedenScraper {
    /**
     * Scrapes a given URL for its XML files.
     * @param rawUrl URl without UTM-Parameters.
     * @return xmlLinkSet, which contains a Set of Strings wich lead to the xml files.
     * @throws Exception
     * @example use "https://www.bundestag.de/ajax/filterlist/de/services/opendata/866354-866354" and "https://www.bundestag.de/ajax/filterlist/de/services/opendata/543410-543410"
     * @author Marius Kurth
     */
    public static List<String> bundestagXmlLinkScraper(String rawUrl) throws Exception {
        Document initialDoc = Jsoup.connect(rawUrl + "?limit=10&noFilterSet=true&offset=0").get();
        int dataHits = Integer.parseInt(initialDoc.select("body").first().child(0).attr("data-hits"));
        List<String> xmlLinkList = new ArrayList<>(0);
        int offset = 0;
        while (offset < dataHits) {
            String fullUrl = rawUrl + "?limit=10&noFilterSet=true&offset=" + offset;
            Document doc = Jsoup.connect(fullUrl).get();
            Elements trRows = doc.select("table.bt-table-data tbody tr");
            for (Element row : trRows) {
                Element xmlLinkElement = row.selectFirst("a.bt-link-dokument");
                if (xmlLinkElement != null) {
                    String xmlUrl = xmlLinkElement.attr("href");
                    xmlLinkList.add("https://www.bundestag.de" + xmlUrl);
                }
            }
            offset += 10; // Iterates through all offsets
        }
        return xmlLinkList;
    }
    /**
     * Scrapes a given Bundestag URL for XML file links, focusing on updates beyond a specified number of already processed files.
     *
     * @param rawUrl The base URL of the Bundestag filterlist page (without UTM parameters).
     * @param alreadyProcessedProtocols The number of XML files already processed (likely from a previous data set).
     * @return A List of Strings containing URLs directly pointing to XML files.
     * @throws Exception If network or parsing errors occur.
     * @example
     *   To start with a fresh scrape:
     *      bundestagXmlLinkScraperUpdate("https://www.bundestag.de/ajax/filterlist/de/services/opendata/866354-866354", 0);
     *   To update a previous scrape where you processed 500 XML files:
     *      bundestagXmlLinkScraperUpdate("https://www.bundestag.de/ajax/filterlist/de/services/opendata/866354-866354", 500);
     * @author Marius Kurth
     */
    public static List<String> bundestagXmlLinkScraperUpdate(String rawUrl, int alreadyProcessedProtocols) throws Exception {
        alreadyProcessedProtocols -= 239; // number of protocols from the 19th period.
        Document initialDoc = Jsoup.connect(rawUrl + "?limit=10&noFilterSet=true&offset=0").get();
        int dataHits = Integer.parseInt(initialDoc.select("body").first().child(0).attr("data-hits"));
        List<String> xmlLinkList = new ArrayList<>(0);
        int offset = 0;
        while (offset < dataHits) {
            String fullUrl = rawUrl + "?limit=10&noFilterSet=true&offset=" + offset;
            Document doc = Jsoup.connect(fullUrl).get();
            Elements trRows = doc.select("table.bt-table-data tbody tr");
            for (Element row : trRows) {
                Element xmlLinkElement = row.selectFirst("a.bt-link-dokument");
                if (xmlLinkElement != null) {
                    String xmlUrl = xmlLinkElement.attr("href");
                    xmlLinkList.add("https://www.bundestag.de" + xmlUrl);
                }
            }
            offset += 10; // Iterates through all offsets
        }
        List<String> updateList = xmlLinkList.stream()
                .limit(dataHits-alreadyProcessedProtocols)
                .collect(Collectors.toList());
        return updateList;
    }
}
