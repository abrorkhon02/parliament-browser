package latex;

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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.eq;

/**
 * Responsible for creating the Latex Exports of the Sitzungen.
 */
public class LatexExporter {

    /**
     * Uses template "allSitzungenLatex.ftl"
     * Latex Export of desired Sitzung with table of content containg Tagesordnungspunkte, all speeches and if available
     * additional info about speaker, including picture.
     * Note: the URL with the highest priority will be chosen for picture.
     * Output in folder src/main/resources/templates/output
     * Might generate compile error, when pictures not in same folder as tex file
     * @param wahlPeriode Wahlperiode of Sitzung
     * @param sitzungsNr SitzungsNummer
     * @throws IOException
     * @throws TemplateException
     */
    public String toTextOneSitzung(int wahlPeriode, int sitzungsNr) throws IOException, TemplateException {
        MongoDBConnectionHandler connectionHandler = new MongoDBConnectionHandler();
        MongoCollection<Document> meineAbgeordneten = connectionHandler.getAbgeordnetenCollection();
        MongoCollection<Document> meineReden = connectionHandler.getDatabase().getCollection("Copy_of_Reden");
        MongoCollection<Document> meineSitzungen = connectionHandler.getSitzungenCollection();
        MongoCollection<Document> meineTagesordnungen = connectionHandler.getTagesordnungPunkteCollection();
        Configuration cf = Configuration.getDefaultConfiguration();
        cf.setDirectoryForTemplateLoading(new File("src/main/resources/templates/"));
        Template templateSitzung = cf.getTemplate("sitzungLatexExport.ftl");
        String outputFilePath = "src/main/resources/templates/output/outputSitzung.tex";


        // Create Sitzung-instances#####################################################################################
        Bson filter = and(eq("wahlPeriode", wahlPeriode), eq("sitzungsNr", sitzungsNr));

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
                                    System.out.println("No speech for this Tagesordnungspunkt.");
                                }
                            }
                            testTagesordnungspunkt.setpRedeListe(testRedenListe);
                            testTagesordnungspunktListe.add(testTagesordnungspunkt);
                        }
                    } else {
                        System.out.println("No Tagesordnungspunkt found in this Sitzung.");
                    }
                }

                // Simplify the RedeImpl list to a list of maps simple properties##########################
                List<Map<String, Object>> simplifiedTagesordnungen = new ArrayList<>();
                for (TagesordnungspunktImpl tagesordnung : testTagesordnungspunktListe) {
                    Map<String, Object> tagesordnungMap = new HashMap<>();
                    tagesordnungMap.put("eintrag", tagesordnung.getEintrag());

                    // Simplify the RedeImpl list to a list of maps simple properties######################
                    List<Map<String, Object>> simplifiedRedeList = new ArrayList<>();
                    for (RedeImpl rede : tagesordnung.getSpeeches()) {
                        Map<String, Object> redeMap = new HashMap<>();
                        redeMap.put("id", rede.getId());
                        redeMap.put("rednerId", rede.getRednerId());
                        redeMap.put("sTotalSentiment", rede.getTotalSentiment());
                        redeMap.put("text", escapeSpecialChars(rede.getTextWithComments()));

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

                // Generate Latex-Export
                Map<String, Object> sitzungExportData = new HashMap<>();
                sitzungExportData.put("pDate", testSitzung.getDate());
                sitzungExportData.put("iSitzungsnummer", testSitzung.getSitzungsnummer());
                sitzungExportData.put("iWahlperiode", testSitzung.getWahlperiode());
                sitzungExportData.put("pSitzungStart", testSitzung.getSitzungsstart());
                sitzungExportData.put("pSitzungEnde", testSitzung.getSitzungsende());
                sitzungExportData.put("tagesordnungen", simplifiedTagesordnungen);

                try (Writer outputSitzung = new FileWriter(outputFilePath)) {
                    templateSitzung.process(sitzungExportData, outputSitzung);
                }
                return outputFilePath;
            } else {
                System.out.println("No Sitzung with this parameters available.");
                return null;
            }
        } catch (IOException | TemplateException e) {
            e.printStackTrace();
            throw e;
        }
    }

    public String toTextThreeSitzungen(int wahlPeriode, int sitzungsNr) throws IOException, TemplateException {
        MongoDBConnectionHandler connectionHandler = new MongoDBConnectionHandler();
        MongoCollection<Document> meineAbgeordneten = connectionHandler.getAbgeordnetenCollection();
        MongoCollection<Document> meineReden = connectionHandler.getDatabase().getCollection("Copy_of_Reden");
        MongoCollection<Document> meineSitzungen = connectionHandler.getSitzungenCollection();
        MongoCollection<Document> meineTagesordnungen = connectionHandler.getTagesordnungPunkteCollection();
        Configuration cf = Configuration.getDefaultConfiguration();
        cf.setDirectoryForTemplateLoading(new File("src/main/resources/templates/"));
        Template templateSitzung = cf.getTemplate("sitzungLatexExport.ftl");
        String outputFilePath = "src/main/resources/templates/output/outputSitzungThree.tex";


        // Create Sitzung-instances#####################################################################################
        Bson filter = and(eq("wahlPeriode", wahlPeriode), eq("sitzungsNr", sitzungsNr));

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
                        Integer j = 0;
                        while (cursorTages.hasNext() && j < 10) {
                            j++;
                            Document document = cursorTages.next();
                            TagesordnungspunktImpl testTagesordnungspunkt = new TagesordnungspunktImpl(document);

                            // Create Rede-instances####################################################################
                            List<String> redenStringListe = testTagesordnungspunkt.getpRedenStringList();
                            Bson filterReden = Filters.in("ID", redenStringListe);
                            List<RedeImpl> testRedenListe = new ArrayList<>(0);

                            try (MongoCursor<Document> cursorReden = meineReden.find(filterReden).iterator()) {
                                if (cursorReden.hasNext()) {
                                    Integer x = 0;
                                    while (cursorReden.hasNext() && x < 10) {
                                        x++;
                                        Document redeDoc = cursorReden.next();
                                        RedeImpl testRedeCursor = new RedeImpl(redeDoc);
                                        testRedenListe.add(testRedeCursor);
                                    }
                                } else {
                                    System.out.println("No speech for this Tagesordnungspunkt.");
                                }
                            }
                            testTagesordnungspunkt.setpRedeListe(testRedenListe);
                            testTagesordnungspunktListe.add(testTagesordnungspunkt);
                        }
                    } else {
                        System.out.println("No Tagesordnungspunkt found in this Sitzung.");
                    }
                }

                // Simplify the RedeImpl list to a list of maps simple properties##########################
                List<Map<String, Object>> simplifiedTagesordnungen = new ArrayList<>();
                for (TagesordnungspunktImpl tagesordnung : testTagesordnungspunktListe) {
                    Map<String, Object> tagesordnungMap = new HashMap<>();
                    tagesordnungMap.put("eintrag", tagesordnung.getEintrag());

                    // Simplify the RedeImpl list to a list of maps simple properties######################
                    List<Map<String, Object>> simplifiedRedeList = new ArrayList<>();
                    for (RedeImpl rede : tagesordnung.getSpeeches()) {
                        Map<String, Object> redeMap = new HashMap<>();
                        redeMap.put("id", rede.getId());
                        redeMap.put("rednerId", rede.getRednerId());
                        redeMap.put("sTotalSentiment", rede.getTotalSentiment());
                        redeMap.put("text", escapeSpecialChars(rede.getTextWithComments()));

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

                // Generate Latex-Export
                Map<String, Object> sitzungExportData = new HashMap<>();
                sitzungExportData.put("pDate", testSitzung.getDate());
                sitzungExportData.put("iSitzungsnummer", testSitzung.getSitzungsnummer());
                sitzungExportData.put("iWahlperiode", testSitzung.getWahlperiode());
                sitzungExportData.put("pSitzungStart", testSitzung.getSitzungsstart());
                sitzungExportData.put("pSitzungEnde", testSitzung.getSitzungsende());
                sitzungExportData.put("tagesordnungen", simplifiedTagesordnungen);

                try (Writer outputSitzung = new FileWriter(outputFilePath)) {
                    templateSitzung.process(sitzungExportData, outputSitzung);
                }
                return outputFilePath;
            } else {
                System.out.println("No Sitzung with this parameters available.");
                return null;
            }
        } catch (IOException | TemplateException e) {
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * Uses template "allSitzungenLatex.ftl"
     * Output in folder src/main/resources/templates/output
     * @throws IOException
     */
    public void toTexAllSitzungen() throws IOException {
        MongoDBConnectionHandler connectionHandler = new MongoDBConnectionHandler();
        MongoCollection<Document> meineSitzungen = connectionHandler.getSitzungenCollection();

        List<Map<String, Object>> simplifiedSitzungenList = new ArrayList<>();

        try (MongoCursor<Document> cursorSitz = meineSitzungen.find().iterator()) {
            while (cursorSitz.hasNext()) {
                Document docSitz = cursorSitz.next();
                SitzungImpl aSitzung = new SitzungImpl(docSitz);

                Map<String, Object> sitzungMap = new HashMap<>();
                sitzungMap.put("iSitzungsnummer", aSitzung.getSitzungsnummer());
                sitzungMap.put("iWahlperiode", aSitzung.getWahlperiode());
                sitzungMap.put("pDate", aSitzung.getDate() != null ? aSitzung.getDate().toString() : "N/A");
                sitzungMap.put("pSitzungStart", aSitzung.getSitzungsstart());
                sitzungMap.put("pSitzungEnde", aSitzung.getSitzungsende());
                sitzungMap.put("pTagesordnungenStringList", aSitzung.getTabeleOfContent());


                simplifiedSitzungenList.add(sitzungMap);
            }
        }

        Map<String, Object> sitzungExportData = new HashMap<>();
        sitzungExportData.put("sitzungen", simplifiedSitzungenList);

        Configuration cf = Configuration.getDefaultConfiguration();
        cf.setDirectoryForTemplateLoading(new File("src/main/resources/templates/"));
        Template templateSitzung;
        try {
            templateSitzung = cf.getTemplate("allSitzungenLatex.ftl");
            Writer outputSitzung = new FileWriter(new File("src/main/resources/templates/output", "outputAllSitzung.tex"));
            templateSitzung.process(sitzungExportData, outputSitzung);
            outputSitzung.flush();
            outputSitzung.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Function takes an URL that leads to a download source and downloads the image, which is then stored in an
     * outputfolder.
     * @param imageUrl URL of image
     * @param outputFolder target folder which stores picture
     * @return filename or "notAvailable"
     */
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

    /**
     * Replaces special characters with \ + char so Latex compiler understands them
     * @param input String (speech)
     * @return output String (speech)
     */
    public static String escapeSpecialChars(String input) {
        String sCommentStart = "<comment>";
        String sCommentEnd = "</comment>";
        String sLatexStart = "\\textcolor{gray}{";
        String sLatexEnd = "}";
        int startIndex = input.indexOf(sCommentStart);

        while (startIndex != -1) {
            int endIndex = input.indexOf(sCommentEnd, startIndex);
            if (endIndex != -1 && startIndex < endIndex) {
                String commentText = input.substring(startIndex + sCommentStart.length(), endIndex);
                input = input.replace(sCommentStart + commentText + sCommentEnd,
                        sLatexStart + commentText + sLatexEnd);
            }
            startIndex = input.indexOf(sCommentStart, startIndex + 1);
        }
        return input.replace("&", "\\&").
                replace("#", "\\#");
    }
}
