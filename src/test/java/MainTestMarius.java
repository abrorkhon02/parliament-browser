import data.importing.BildScraper;
import data.importing.RedenScraper;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class MainTestMarius {
    public static void main(String[] args) {
        List<String> xmlLinkList20 = new ArrayList<>(0);
        List<String> xmlLinkList19 = new ArrayList<>(0);
        List<String> xmlLinkListTestUpdate = new ArrayList<>(0);
        try {
            xmlLinkList20 = RedenScraper.bundestagXmlLinkScraper("https://www.bundestag.de/ajax/filterlist/de/services/opendata/866354-866354");
            xmlLinkList19 = RedenScraper.bundestagXmlLinkScraper("https://www.bundestag.de/ajax/filterlist/de/services/opendata/543410-543410");
            xmlLinkListTestUpdate = RedenScraper.bundestagXmlLinkScraperUpdate("https://www.bundestag.de/ajax/filterlist/de/services/opendata/866354-866354",
                    393);

        } catch (Exception e) {
            System.out.println("Erstellung Links failed");
        }
        System.out.println("Größe von xmlLinkList20: " + xmlLinkList20.size());
        System.out.println("Größe von xmlLinkList19: " + xmlLinkList19.size());
        System.out.println("Größe von xmlLinkListTestUpdate: " + xmlLinkListTestUpdate.size());
        for (String s:xmlLinkListTestUpdate) {
            System.out.println(s);
        }

//-----------------------------------PictureScrapeTest---------------------------------------------
        try {
            List<Document> bildListe = new ArrayList<>(BildScraper.bundestagPictureLinkScraper("Lindner", "Christian"));
            for (Document d: bildListe) {
                System.out.println(d);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
}
