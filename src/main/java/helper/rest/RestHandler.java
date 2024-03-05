package helper.rest;

import com.google.gson.Gson;
import com.mongodb.client.*;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Projections;
import data.api.RestHandlerInterface;
import database.MongoDBConnectionHandler;
import database.MongoDBDataManager;
import freemarker.template.Configuration;
import helper.nlp.NLPHandler;
import org.bson.Document;
import org.bson.conversions.Bson;
import spark.ModelAndView;
import spark.Spark;
import spark.template.freemarker.FreeMarkerEngine;

import java.io.File;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static spark.Spark.get;

public class RestHandler implements RestHandlerInterface {

    private static Configuration cf = Configuration.getDefaultConfiguration();
    private MongoDBDataManager dataManager;
    private NLPHandler nlpHandler;

    public static Gson gson = new Gson();

    private MongoCollection<Document> abgeordnetenCollection;
    private MongoCollection<Document> redenCollection;
    private MongoCollection<Document> nlpCollection;

    @Override
    public void init(MongoDBDataManager dataManager) throws Exception {
        MongoDBConnectionHandler connectionHandler =  new MongoDBConnectionHandler();
        //this.abgeordnetenCollection = connectionHandler.getAbgeordnetenCollection();
        //this.redenCollection = connectionHandler.getRedeCollection();
        //this.nlpCollection = connectionHandler.getNlpCollection();
        this.dataManager = dataManager;
        this.nlpHandler = new NLPHandler();
        Spark.port(8080);
        Spark.init();
        setupFreeMarker();
    }

    @Override
    public void setupFreeMarker() throws Exception {
        cf.setDirectoryForTemplateLoading(new File("src/main/resources/templates/"));

        Spark.redirect.get("/", "/html/home");

        Spark.get("/home", "text/html", (req, res) -> {

            Map<String, Object> attributes = new HashMap<>();

            return new ModelAndView(attributes, "index.ftl");
        }, new FreeMarkerEngine(cf));

        Spark.get("/meineDaten", "text/html", (req, res) -> {

            Map<String, Object> attributes = new HashMap<>();

            return new ModelAndView(attributes, "meineDaten.ftl");
        }, new FreeMarkerEngine(cf));

        Spark.get("/dashboard", "text/html", (req, res) -> {

            Map<String, Object> attributes = new HashMap<>();
            attributes.put("speechDataJson", gson.toJson(fetchSpeechCountBySpeaker()));
            attributes.put("sentimentDataJson", gson.toJson(fetchSentimentsFromDB()));
            attributes.put("namedEntitiesDataJson", gson.toJson(fetchNamedEntitiesFromDB()));

            return new ModelAndView(attributes, "dashboard.ftl");
        }, new FreeMarkerEngine(cf));

        get("/speechesByDate", (req, res) -> {
            String startDate = req.queryParams("start");
            String endDate = req.queryParams("end");
            Map<String, Long> speechesData = fetchSpeechCountByDate(startDate, endDate);
            res.type("application/json");
            return gson.toJson(speechesData);
        });

        Spark.get("/abgeordnete", "text/html", (req, res) -> {

            Map<String, Object> attributes = new HashMap<>();
            List<Map<String, Object>> abgeordneteData = getStammdaten();

            attributes.put("abgeordnete", abgeordneteData);

            return new ModelAndView(attributes, "abgeordnete.ftl");
        }, new FreeMarkerEngine(cf));

        Spark.get("/searchAbgeordnete", "text/html", (req, res) -> {

            String searchTerm = req.queryParams("search");
            List<Map<String, Object>> searchResults = searchAbgeordnete(searchTerm);
            Map<String, Object> attributes = new HashMap<>();

            attributes.put("searchResults", searchResults);

            return new ModelAndView(attributes, "reden.ftl");
        }, new FreeMarkerEngine(cf));

        Spark.get("/reden", "text/html", (req, res) -> {

            Map<String, Object> attributes = new HashMap<>();
            List<Map<String, Object>> speechesData = getReden();

            attributes.put("speeches", speechesData);

            return new ModelAndView(attributes, "reden.ftl");
        }, new FreeMarkerEngine(cf));

        Spark.get("/searchReden", "text/html", (req, res) -> {

            String searchTerm = req.queryParams("search");
            List<Map<String, Object>> searchResults = searchSpeechById(searchTerm);
            Map<String, Object> attributes = new HashMap<>();

            attributes.put("searchResults", searchResults);

            return new ModelAndView(attributes, "reden.ftl");
        }, new FreeMarkerEngine(cf));

        Spark.get("/meineDaten", "text/html", (req, res) -> {

            Map<String, Object> attributes = new HashMap<>();

            return new ModelAndView(attributes, "meineDaten.ftl");
        }, new FreeMarkerEngine(cf));

        Spark.get("/login", "text/html", (req, res) -> {

            Map<String, Object> attributes = new HashMap<>();

            return new ModelAndView(attributes, "login.ftl");
        }, new FreeMarkerEngine(cf));

        //--------------------------------------------------------------------------------------------------------------

        Spark.post("/debates-add", (req, res) -> {
            // Logic to add a new debate
            return null;
        });

        Spark.put("/debates-update/:id", (req, res) -> {
            // Logic to update debate by id
            return null;
        });

        Spark.delete("/debates-delete/:id", (req, res) -> {
            // Logic to delete debate by id
            return null;
        });

        Spark.post("/user-add", (req, res) -> {
            // Logic to add a new user
            return null;
        });

        Spark.put("/user-update/:id", (req, res) -> {
            // Logic to update user by id
            return null;
        });

        Spark.delete("/user-delete/:id", (req, res) -> {
            // Logic to delete user by id
            return null;
        });

        Spark.post("/export-latex", (req, res) -> {
            // Logic to export debates to LaTeX
            return null;
        });

        Spark.get("/export/preview/:id", (req, res) -> {
            // Logic to generate and return a preview of the export
            return null;
        });
    }

    /**
     * Konvertiert ein MongoDB-Dokument in ein Map-Objekt für Abgeordnetendaten.
     *
     * @param doc Das MongoDB-Dokument.
     * @return Eine Map mit Abgeordnetendaten.
     */
    private Map<String, Object> documentToAbgeordneteMap(Document doc) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", doc.getString("_id"));
        map.put("name", doc.getString("Name"));
        map.put("firstName", doc.getString("Vorname"));
        map.put("title", doc.getString("Anrede"));
        map.put("geburtsdatum", doc.getDate("Geburtsdatum"));
        map.put("geburtsort", doc.getString("Geburtsort"));
        map.put("sterbedatum", doc.getDate("Sterbedatum"));
        map.put("geschlecht", doc.getString("Geschlecht"));
        map.put("beruf", doc.getString("Beruf"));
        map.put("akademischertitel", doc.getString("AkadTitel"));
        map.put("religion", doc.getString("Religion"));
        map.put("vita", doc.getString("Vita"));
        map.put("partei", doc.getString("Partei"));

        List<Map<String, Object>> fraktionenList = doc.getList("Fraktionen", Document.class)
                .stream()
                .map(fraktion -> {
                    Map<String, Object> fraktionMap = new HashMap<>();
                    fraktionMap.put("name", fraktion.getString("name"));
                    return fraktionMap;
                })
                .collect(Collectors.toList());
        map.put("fraktionen", fraktionenList);

        List<Map<String, Object>> wahlperiodenList = doc.getList("Wahlperioden", Document.class)
                .stream()
                .map(wahlperiode -> {
                    Map<String, Object> wpMap = new HashMap<>();
                    wpMap.put("wp", wahlperiode.getInteger("wp"));
                    wpMap.put("von", wahlperiode.getDate("von"));
                    wpMap.put("bis", wahlperiode.getDate("bis"));
                    wpMap.put("mandatsart", wahlperiode.getString("mandatsart"));
                    List<String> fraktionenNames = wahlperiode.getList("institutionen", Document.class)
                            .stream()
                            .map(institution -> institution.getString("name"))
                            .collect(Collectors.toList());
                    wpMap.put("fraktionen", fraktionenNames);
                    return wpMap;
                })
                .collect(Collectors.toList());
        map.put("wahlperioden", wahlperiodenList);
        return map;
    }

    /**
     * Sucht nach Abgeordneten in der Datenbank anhand eines Suchbegriffs.
     *
     * @param searchQuery Der Suchbegriff.
     * @return Eine Liste von Abgeordnetendaten, die dem Suchbegriff entsprechen.
     */
    public List<Map<String, Object>> searchAbgeordnete(String searchQuery) {
        searchQuery = searchQuery.trim();
        if (searchQuery.isEmpty()) {
            return Collections.emptyList();
        }
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("abgeordnete");

        Bson filter;
        String[] searchTerms = searchQuery.split("\\s+");

        if (searchTerms.length > 1) {
            Pattern firstNamePattern = Pattern.compile(searchTerms[0], Pattern.CASE_INSENSITIVE);
            Pattern lastNamePattern = Pattern.compile(searchTerms[1], Pattern.CASE_INSENSITIVE);

            filter = Filters.and(
                    Filters.regex("Vorname", firstNamePattern),
                    Filters.regex("Name", lastNamePattern)
            );
        } else {
            Pattern regex = Pattern.compile(searchTerms[0], Pattern.CASE_INSENSITIVE);
            filter = Filters.or(
                    Filters.regex("Vorname", regex),
                    Filters.regex("Name", regex)
            );
        }
        FindIterable<Document> documents = collection.find(filter);
        return StreamSupport.stream(documents.spliterator(), false)
                .map(this::documentToAbgeordneteMap)
                .collect(Collectors.toList());
    }

    /**
     * Sucht nach einer parlamentarischen Rede anhand ihrer ID in der Datenbank.
     *
     * @param speechId Die ID der gesuchten Rede.
     * @return Eine Liste von Rededaten, die der gesuchten ID entsprechen.
     */
    public List<Map<String, Object>> searchSpeechById(String speechId) {
        if (speechId == null || speechId.trim().isEmpty()) {
            return Collections.emptyList();
        }
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("abramiMusterlösung");

        Bson filter = Filters.eq("ID", speechId.trim());
        Bson projectionFields = Projections.fields(
                Projections.include("ID", "Text", "Sentences", "NamedEntities")
        );

        FindIterable<Document> documents = collection.find(filter).projection(projectionFields);
        List<Map<String, Object>> searchResults = new ArrayList<>();
        for (Document doc : documents) {
            Map<String, Object> speechMap = new HashMap<>();
            speechMap.put("ID", doc.getString("ID"));
            speechMap.put("Text", doc.getString("Text"));

            List<Map<String, Object>> sentencesWithSentiment = new ArrayList<>();
            List<Document> sentences = doc.getList("Sentences", Document.class);
            if (sentences != null) {
                for (Document sentenceDoc : sentences) {
                    Map<String, Object> sentenceMap = new HashMap<>();
                    sentenceMap.put("Sentence", sentenceDoc.getString("Sentence"));
                    sentenceMap.put("Sentiment", sentenceDoc.getString("Sentiment"));
                    sentencesWithSentiment.add(sentenceMap);
                }
            }
            speechMap.put("Sentences", sentencesWithSentiment);

            List<String> namedEntities = doc.getList("NamedEntities", String.class, Collections.emptyList());
            speechMap.put("NamedEntities", namedEntities);

            searchResults.add(speechMap);
        }
        return searchResults;
    }

    @Override
    public List<Map<String, Object>> getStammdaten() {
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("abgeordnete");
        FindIterable<Document> documents = collection.find();
        List<Map<String, Object>> abgeordneteData = new ArrayList<>();
        for (Document doc : documents) {
            Map<String, Object> abgeordneteMap = new HashMap<>();
            abgeordneteMap.put("id", doc.getString("_id"));
            abgeordneteMap.put("name", doc.getString("Name"));
            abgeordneteMap.put("firstName", doc.getString("Vorname"));
            abgeordneteMap.put("title", doc.getString("Anrede"));
            abgeordneteMap.put("geburtsdatum", doc.getDate("Geburtsdatum"));
            abgeordneteMap.put("geburtsort", doc.getString("Geburtsort"));
            abgeordneteMap.put("sterbedatum", doc.getDate("Sterbedatum"));
            abgeordneteMap.put("geschlecht", doc.getString("Geschlecht"));
            abgeordneteMap.put("beruf", doc.getString("Beruf"));
            abgeordneteMap.put("akademischertitel", doc.getString("AkadTitel"));
            abgeordneteMap.put("religion", doc.getString("Religion"));
            abgeordneteMap.put("vita", doc.getString("Vita"));
            abgeordneteMap.put("partei", doc.getString("Partei"));
            Map<String, Object> groupedFraktionen = new HashMap<>();
            List<Document> wahlperiodenDocs = doc.getList("Wahlperioden", Document.class);
            for (Document wahlperiodeDoc : wahlperiodenDocs) {
                String wpNumber = String.valueOf(wahlperiodeDoc.getInteger("wp"));
                List<Document> institutionenDocs = wahlperiodeDoc.getList("institutionen", Document.class);
                List<String> fraktionNames = institutionenDocs.stream()
                        .map(institution -> institution.getString("name"))
                        .collect(Collectors.toList());

                Map<String, Object> wpDetails = new HashMap<>();
                wpDetails.put("von", wahlperiodeDoc.getDate("von"));
                wpDetails.put("bis", wahlperiodeDoc.getDate("bis"));
                wpDetails.put("mandatsart", wahlperiodeDoc.getString("mandatsart"));
                wpDetails.put("fraktionen", fraktionNames);

                if (wahlperiodeDoc.containsKey("mandate")) {
                    List<Document> mandateDocs = wahlperiodeDoc.getList("mandate", Document.class);
                    List<Map<String, Object>> mandateDetails = mandateDocs.stream()
                            .map(mandat -> {
                                Map<String, Object> mandatMap = new HashMap<>();
                                mandatMap.put("typ", mandat.getString("typ"));
                                mandatMap.put("details", mandat.getString("details"));
                                return mandatMap;
                            })
                            .collect(Collectors.toList());
                    wpDetails.put("mandate", mandateDetails);
                }
                groupedFraktionen.put(wpNumber, wpDetails);
            }
            abgeordneteMap.put("groupedFraktionen", groupedFraktionen);
            abgeordneteData.add(abgeordneteMap);
        }
        return abgeordneteData;
    }

    @Override
    public List<Map<String, Object>> getReden() {
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("abramiMusterlösung");

        Bson projectionFields = Projections.fields(
                Projections.include("ID", "Text", "Sentences", "NamedEntities")
        );

        FindIterable<Document> documents = collection.find().projection(projectionFields);
        List<Map<String, Object>> speechesData = new ArrayList<>();

        for (Document doc : documents) {
            String id = doc.getString("ID");
            String text = doc.getString("Text");
            List<Map<String, Object>> sentences = (List<Map<String, Object>>) doc.get("Sentences");
            List<String> namedEntities = (List<String>) doc.get("NamedEntities");

            List<Map<String, Object>> sentencesWithSentiment = new ArrayList<>();
            if (sentences != null) {
                for (Map<String, Object> sentenceDoc : sentences) {
                    Map<String, Object> sentenceMap = new HashMap<>();
                    sentenceMap.put("Sentence", sentenceDoc.get("Sentence"));
                    sentenceMap.put("Sentiment", sentenceDoc.get("Sentiment"));
                    sentencesWithSentiment.add(sentenceMap);
                }
            }
            Map<String, Object> speechMap = new HashMap<>();
            speechMap.put("ID", id);
            speechMap.put("Text", text);
            speechMap.put("Sentences", sentencesWithSentiment);
            speechMap.put("NamedEntities", namedEntities);

            speechesData.add(speechMap);
        }
        return speechesData;
    }

    public Map<String, Long> fetchSpeechCountBySpeaker() {
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("speech");
        Map<String, Long> speechCount = new HashMap<>();
        collection.aggregate(
                Arrays.asList(
                        Aggregates.group("$speaker", Accumulators.sum("count", 1))
                )
        ).forEach((Consumer<? super Document>) doc -> {
            Number count = (Number) doc.get("count"); // Retrieve count as Number
            speechCount.put(doc.getString("_id"), count.longValue()); // Convert to Long
        });
        return speechCount;
    }

    public List<Map<String, Object>> fetchNamedEntitiesFromDB() {
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("nlp_results_abrami");

        // Adjust the projection to only include ID and NamedEntities
        Bson projectionFields = Projections.fields(
                Projections.include("ID", "NamedEntities")
        );

        FindIterable<Document> documents = collection.find().projection(projectionFields);
        List<Map<String, Object>> namedEntitiesData = new ArrayList<>();

        for (Document doc : documents) {
            String id = doc.getString("ID");
            // Directly retrieve NamedEntities without fetching Sentences
            List<String> namedEntities = (List<String>) doc.get("NamedEntities");

            Map<String, Object> entitiesMap = new HashMap<>();
            entitiesMap.put("ID", id);
            entitiesMap.put("NamedEntities", namedEntities);

            namedEntitiesData.add(entitiesMap);
        }
        return namedEntitiesData;
    }

    public List<Map<String, Object>> fetchSentimentsFromDB() {
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("nlp_results_abrami");

        // Adjust projection to only include Sentences (assuming Sentiment data is within Sentences)
        Bson projectionFields = Projections.fields(
                Projections.include("ID", "Sentences.Sentiment")
        );

        FindIterable<Document> documents = collection.find().projection(projectionFields);
        List<Map<String, Object>> sentimentsData = new ArrayList<>();

        for (Document doc : documents) {
            String id = doc.getString("ID");
            List<Map<String, Object>> sentences = (List<Map<String, Object>>) doc.get("Sentences");

            List<Map<String, Object>> sentencesWithSentiment = new ArrayList<>();
            if (sentences != null) {
                for (Map<String, Object> sentenceDoc : sentences) {
                    // Extract only the Sentiment data
                    if(sentenceDoc.containsKey("Sentiment")) {
                        Map<String, Object> sentimentMap = new HashMap<>();
                        sentimentMap.put("Sentiment", sentenceDoc.get("Sentiment"));
                        sentencesWithSentiment.add(sentimentMap);
                    }
                }
            }
            Map<String, Object> sentimentDataMap = new HashMap<>();
            sentimentDataMap.put("ID", id);
            sentimentDataMap.put("Sentences", sentencesWithSentiment);

            sentimentsData.add(sentimentDataMap);
        }
        return sentimentsData;
    }

    public Map<String, Long> fetchSpeechCountByDate(String startDate, String endDate) {
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("speech");

        // Convert startDate and endDate from String to long
        long startMillis = LocalDate.parse(startDate).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        long endMillis = LocalDate.parse(endDate).plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();

        Bson matchStage = Aggregates.match(
                Filters.and(
                        Filters.gte("protocol.date", startMillis),
                        Filters.lt("protocol.date", endMillis)
                )
        );

        Bson groupStage = Aggregates.group("$speaker", Accumulators.sum("count", 1));

        List<Bson> pipeline = Arrays.asList(matchStage, groupStage);
        AggregateIterable<Document> result = collection.aggregate(pipeline);

        Map<String, Long> speechCountBySpeaker = new HashMap<>();
        for (Document doc : result) {
            String speakerId = doc.getString("_id");
            long count;
            Object countObj = doc.get("count");
            if (countObj instanceof Integer) {
                count = ((Integer) countObj).longValue();
            } else if (countObj instanceof Long) {
                count = (Long) countObj;
            } else {
                throw new IllegalArgumentException("Count is not a recognized number type");
            }
            speechCountBySpeaker.put(speakerId, count);
        }
        return speechCountBySpeaker;
    }

    @Override
    public List<Map<String, Object>> getNLP() {
        return null;
    }
}
