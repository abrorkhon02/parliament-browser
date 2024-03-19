import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.Filters;
import data.impl.AbgeordnetenImpl;
import data.impl.RedeImpl;
import data.impl.SitzungImpl;
import data.impl.TagesordnungspunktImpl;
import database.MongoDBConnectionHandler;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.and;

public class TestLatexExport {
    /**
     * Note: the URL with the highest priority will be chosen for picture.
     * @param args
     * @throws IOException
     * @throws TemplateException
     */
    public static void main(String[] args) throws IOException, TemplateException {
        MongoDBConnectionHandler connectionHandler = new MongoDBConnectionHandler();

        MongoCollection<Document> meineAbgeordneten = connectionHandler.getAbgeordnetenCollection();
        MongoCollection<Document> meineReden = connectionHandler.getRedeCollection();
        MongoCollection<Document> meineSitzungen = connectionHandler.getSitzungenCollection();
        MongoCollection<Document> meineTagesordnungen = connectionHandler.getTagesordnungenCollection();

        // Create Sitzung-instances#####################################################################################

        Bson filter = and(eq("wahlPeriode", 19), eq("sitzungsNr", 239));

        try (MongoCursor<Document> cursor = meineSitzungen.find(filter).iterator()) {
            if (cursor.hasNext()) {
                Document doc = cursor.next();
                SitzungImpl testSitzung = new SitzungImpl(doc);

                // Create Tagesordnungspunkte-instances#################################################################
                List<String> taggiList = testSitzung.getpTagesordnungenStringList();
                Bson filterTages = Filters.in("uniqueID", taggiList);
                List<TagesordnungspunktImpl> testTagesordnungspunktListe = new ArrayList<>(0);

                try (MongoCursor<Document> cursorTages = meineTagesordnungen.find(filterTages).iterator()) {
                    if (cursorTages.hasNext()) {
                        while (cursorTages.hasNext()) {
                            Document document = cursorTages.next();
                            TagesordnungspunktImpl testTagesordnungspunkt = new TagesordnungspunktImpl(document);

                            // Create Rede-instances####################################################################
                            List<String> redenStringListe = testTagesordnungspunkt.getpRedenStringList();
                            Bson filterReden = Filters.in("ID", redenStringListe);
                            List<RedeImpl> testRedenListe = new ArrayList<>(0);

                            try (MongoCursor<Document> cursorReden = meineReden.find(filterReden).iterator()) {
                                if (cursorReden.hasNext()) {
                                    while (cursorReden.hasNext()) {
                                        Document redeDoc = cursorReden.next();
                                        RedeImpl testRedeCursor = new RedeImpl(redeDoc);
                                        testRedenListe.add(testRedeCursor);
                                    }
                                } else {
                                    System.out.println("No documents found with the given criteria.");
                                }
                            }
                            testTagesordnungspunkt.setpRedeListe(testRedenListe);
                            testTagesordnungspunktListe.add(testTagesordnungspunkt);
                        }
                    } else {
                        System.out.println("No documents found with the given criteria.");
                    }
                }
                // Simplify the RedeImpl list to a list of maps or a list of simple properties##########################
                List<Map<String, Object>> simplifiedTagesordnungen = new ArrayList<>();
                for (TagesordnungspunktImpl tagesordnung : testTagesordnungspunktListe) {
                    Map<String, Object> tagesordnungMap = new HashMap<>();
                    tagesordnungMap.put("eintrag", tagesordnung.getEintrag());
                    // Simplify the RedeImpl list to a list of maps or a list of simple properties######################
                    List<Map<String, Object>> simplifiedRedeList = new ArrayList<>();
                    for (RedeImpl rede : tagesordnung.getSpeeches()) {
                        Map<String, Object> redeMap = new HashMap<>();
                        redeMap.put("id", rede.getId());
                        redeMap.put("rednerId", rede.getRednerId());
                        redeMap.put("text", rede.getText());
                        //Create Abgeordnete instances##################################################################
                        Document abgeordneterDoc = meineAbgeordneten.find(Filters.eq("ID",
                                rede.getRednerId())).first();
                        AbgeordnetenImpl currAbgeordneter = null;
                        try {
                            currAbgeordneter = new AbgeordnetenImpl(abgeordneterDoc);
                        } catch (Exception e) {
                            currAbgeordneter = new AbgeordnetenImpl((String) rede.getRednerId());
                        }
                        Map<String, Object> abgeordneterMap = new HashMap<>();
                        abgeordneterMap.put("name", currAbgeordneter.getName());
                        abgeordneterMap.put("vorname", currAbgeordneter.getVorname());
                        abgeordneterMap.put("id", currAbgeordneter.getId());
                        abgeordneterMap.put("highestPriorityUrl", currAbgeordneter.getHighestPriorityUrl());


                        //Download URLs#################################################################################
                        String sdownloadURL = downloadImage(currAbgeordneter.getHighestPriorityUrl(),
                                "src/main/resources/templates/output");
                        abgeordneterMap.put("filename", sdownloadURL);

                        redeMap.put("abgeordneter", abgeordneterMap);
                        simplifiedRedeList.add(redeMap);
                    }
                    tagesordnungMap.put("pRedeListe", simplifiedRedeList);
                    simplifiedTagesordnungen.add(tagesordnungMap);
                }

                //Generate Latex-Export#################################################################################
                Map<String, Object> sitzungExportData = new HashMap<>();
                sitzungExportData.put("pDate", testSitzung.getDate());
                sitzungExportData.put("iSitzungsnummer", testSitzung.getSitzungsnummer());
                sitzungExportData.put("iWahlperiode", testSitzung.getWahlperiode());
                sitzungExportData.put("pSitzungStart", testSitzung.getSitzungsstart());
                sitzungExportData.put("pSitzungEnde", testSitzung.getSitzungsende());
                sitzungExportData.put("tagesordnungen", simplifiedTagesordnungen);

                Configuration cf = Configuration.getDefaultConfiguration();
                cf.setDirectoryForTemplateLoading(new File("src/main/resources/templates/"));
                Template templateSitzung = cf.getTemplate("sitzungLatexExport.ftl");

                Writer outputSitzung = new FileWriter(new File("src/main/resources/templates/output",
                        "outputSitzung.tex"));
                templateSitzung.process(sitzungExportData, outputSitzung);
                outputSitzung.flush();


            } else {
                System.out.println("No document matches the given criteria.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String downloadImage(String imageUrl, String outputFolder) {
        if ("notAvailable".equals(imageUrl)) {
            return "notAvailable";
        }
        try {
            URL url = new URL(imageUrl);
            String fileName = url.getFile();
            fileName = fileName.substring(fileName.lastIndexOf('/') + 1);
            Path targetPath = new File(outputFolder + File.separator + fileName).toPath();
            Files.createDirectories(targetPath.getParent());

            try (InputStream in = url.openStream()) {
                Files.copy(in, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }
            return fileName;
        } catch (IOException e) {
            e.printStackTrace();
            return "notAvailable";
        }
    }

}
