package data.importing;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BildScraper {
    /**
     * Scrapes image data from the Bundestag picture database and returns a list of BSON documents.
     * The scraped data includes a unique picture ID, priority (set to 0), the image URL,
     * a description (if available), and the photographer's name (if available).
     *
     * @param name The last name of the person to search for.
     * @param vorname The first name of the person to search for.
     * @return A list of BSON documents, each containing scraped image data.
     * @throws Exception If an error occurs during the scraping process.
     */
    public static List<org.bson.Document> bundestagPictureLinkScraper(String name, String vorname) throws Exception {
        String url = "https://bilddatenbank.bundestag.de/search/picture-result?filterQuery%5Bname%5D%5B%5D="+name+"%2C+"+vorname+"&sortVal=2";
        Document doc = Jsoup.connect(url).get();

        Elements containers = doc.getElementsByClass("item");
        List<org.bson.Document> docList = new ArrayList<>(0);

        int numberIncrement = 1;
        for (Element container : containers) {
            Element imageElement = container.getElementsByTag("img").first();
            String imageUrl = imageElement.attr("src");
            if (!imageUrl.contains("data")){
                org.bson.Document dDoc = new org.bson.Document();
                String fullUrl = "https://bilddatenbank.bundestag.de"+imageUrl;
                dDoc.append("pictureId", numberIncrement);
                numberIncrement++;
                dDoc.append("priority", 0);
                dDoc.append("url", fullUrl);
                String additionalInformation = imageElement.attr("title");
                dDoc.append("description", extractDesription(additionalInformation));
                dDoc.append("photographer", getFotograf(additionalInformation));
                docList.add(dDoc);
            }
        }
        return docList;
    }

    /**
     *
     * @param fullString that contains info about Fotograf/in
     * @return The extracted photographers name
     */
    public static String getFotograf(String fullString) {
        String[] parts = fullString.split("Fotograf/in:");
        if (parts.length >= 2) {
            return parts[1].trim();
        } else {
            return "";
        }
    }

    /**
     * Extracts a description from a text string, delimited by colons (:) and
     * ending at the last period (.).
     *
     * @param text The input text string that contains a description.
     * @return The extracted description, or an empty string if no suitable description is found.
     */
    public static String extractDesription(String text) {
        int start = text.indexOf(':');
        if (start == -1) {
            return "";
        }
        int end = text.indexOf(':', start + 1);
        if (end == -1) {
            end = text.length();
        }
        // extract text between ":"
        String extractedText = text.substring(start + 1, end).trim();
        int endPoint = extractedText.lastIndexOf('.');
        if (endPoint == -1) {
            return extractedText;
        }
        // extracts text until last "."
        String trimmedText = extractedText.substring(0, endPoint + 1).trim();
        return trimmedText;
    }
}
