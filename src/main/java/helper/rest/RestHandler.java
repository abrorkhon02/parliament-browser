package helper.rest;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Projections;
import data.api.RestHandlerInterface;
import database.MongoDBDataManager;
import freemarker.template.Configuration;
import helper.nlp.NLPHandler;
import org.bson.Document;
import org.bson.conversions.Bson;
import spark.ModelAndView;
import spark.Spark;
import spark.template.freemarker.FreeMarkerEngine;

import java.io.File;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class RestHandler implements RestHandlerInterface {

    private static Configuration cf = Configuration.getDefaultConfiguration();
    private MongoDBDataManager dataManager;
    private NLPHandler nlpHandler;

    public void initTest() throws Exception {
        Spark.port(8080);
        Spark.init();
        setupFreeMarker();
    }

    @Override
    public void init(MongoDBDataManager dataManager) throws Exception {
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

        Spark.get("/dashboard", "text/html", (req, res) -> {

            Map<String, Object> attributes = new HashMap<>();

            return new ModelAndView(attributes, "dashboard.ftl");
        }, new FreeMarkerEngine(cf));

        Spark.get("/abgeordnete", "text/html", (req, res) -> {

            Map<String, Object> attributes = new HashMap<>();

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
     * Sucht nach Abgeordneten in der Datenbank anhand eines Suchbegriffs.
     *
     * @param searchQuery Der Suchbegriff.
     * @return Eine Liste von Abgeordnetendaten, die dem Suchbegriff entsprechen.
     */
    public List<Map<String, Object>> searchAbgeordnete(String searchQuery) {
        return null;
    }

    /**
     * Sucht nach einer parlamentarischen Rede anhand ihrer ID in der Datenbank.
     *
     * @param speechId Die ID der gesuchten Rede.
     * @return Eine Liste von Rededaten, die der gesuchten ID entsprechen.
     */
    public List<Map<String, Object>> searchSpeechById(String speechId) {
        return null;
    }

    @Override
    public List<Map<String, Object>> getStammdaten() {
        return null;
    }

    @Override
    public List<Map<String, Object>> getReden() {
        return null;
    }

    @Override
    public List<Map<String, Object>> getNLP() {
        return null;
    }
}
