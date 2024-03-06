import data.impl.KommentarImpl;
import data.impl.RedeImpl;
import data.impl.SitzungImpl;
import data.importing.BildScraper;
import data.importing.RedenImport;
import data.importing.RedenScraper;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class TestScrapenUndParsenMarius {
    public static void main(String[] args) {
        List<String> xmlLinkList20 = new ArrayList<>(0);
        List<String> xmlLinkList19 = new ArrayList<>(0);
        List<String> xmlLinkListTestUpdate = new ArrayList<>(0);
        try {
            xmlLinkList20 = RedenScraper.bundestagXmlLinkScraper("https://www.bundestag.de/ajax/filterlist/de/services/opendata/866354-866354");
            xmlLinkList19 = RedenScraper.bundestagXmlLinkScraper("https://www.bundestag.de/ajax/filterlist/de/services/opendata/543410-543410");
            //Nachfolgend die Funktion wie später die updates gemacht werden
            //Das Integer Argument wird mit count(Documents) in Sitzungen-Collection erhalten.
            xmlLinkListTestUpdate = RedenScraper.bundestagXmlLinkScraperUpdate("https://www.bundestag.de/ajax/filterlist/de/services/opendata/866354-866354",
                    393);

        } catch (Exception e) {
            System.out.println("Erstellung Links failed");
            e.printStackTrace();
        }
        System.out.println("Größe von xmlLinkList20: " + xmlLinkList20.size());
        System.out.println("Größe von xmlLinkList19: " + xmlLinkList19.size());
        System.out.println("Größe von xmlLinkListTestUpdate: " + xmlLinkListTestUpdate.size());
        for (String s:xmlLinkListTestUpdate) {
            System.out.println(s);
        }

////-----------------------------------PictureScrapeTest---------------------------------------------
        try {
            List<Document> bildListe = new ArrayList<>(BildScraper.bundestagPictureLinkScraper("Lindner", "Christian"));
            for (Document d: bildListe) {
                System.out.println(d);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        //-------------------------------ParsingTest----------------------------------
        try {
            List<String> combinedList = new ArrayList<>(xmlLinkList19);
            combinedList.addAll(xmlLinkList20);

            RedenImport redenImport = new RedenImport();
//            redenImport.importReden(xmlLinkListTestUpdate);
            redenImport.importReden(combinedList);
            List<RedeImpl> redenListe = redenImport.getRedeList();
            List<KommentarImpl> kommentarList = redenImport.getKommentarList();
            List<SitzungImpl> sitzungList = redenImport.getSitzungList();
            System.out.println("ParsingTest hat geklappt");
            System.out.println("Anzahl der geparsten Reden: "+ redenListe.size());
            System.out.println("Anzahl der geparsten Sitzungen: "+ sitzungList.size());
            System.out.println("Anzahl der geparsten Kommentare: "+ kommentarList.size());
            redenListe = redenListe.subList(0,5); //reduce size manually REMOVE LATER (für bessere Lesbarkeit der Ausgabe)
            for (RedeImpl r:redenListe) {
                System.out.println(r.getId());
                System.out.println(r.getDatum());
                System.out.println(r.getRednerId());
                System.out.println(r.getText());
                System.out.println(r.getTextWithComments());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
}
