package helper.rest;

import data.api.RestHandlerInterface;
import database.MongoDBDataManager;
import freemarker.template.Configuration;
import spark.ModelAndView;
import spark.Spark;
import spark.template.freemarker.FreeMarkerEngine;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RestHandler implements RestHandlerInterface {

    private static Configuration cf = Configuration.getDefaultConfiguration();
    private MongoDBDataManager dataManager;

    public void initTest() throws Exception {
        Spark.port(8080);
        Spark.init();
        setupFreeMarker();
    }

    @Override
    public void init(MongoDBDataManager dataManager) throws Exception {
        this.dataManager = dataManager;
        Spark.port(8080);
        Spark.init();
        setupFreeMarker();
    }

    @Override
    public void setupFreeMarker() throws Exception {
        cf.setDirectoryForTemplateLoading(new File("src/main/resources/templates/"));

        Spark.redirect.get("/", "/home");

        Spark.get("/home", "text/html", (req, res) -> {

            Map<String, Object> attributes = new HashMap<>();
            attributes.put("title", "Parliament Browser");
            attributes.put("author", "Yoda Coding");

            return new ModelAndView(attributes, "index.ftl");
        }, new FreeMarkerEngine(cf));

        Spark.get("/settings", "text/html", (req, res) -> {

            Map<String, Object> attributes = new HashMap<>();
            attributes.put("title", "Settings");

            return new ModelAndView(attributes, "settings.ftl");
        }, new FreeMarkerEngine(cf));

        Spark.get("/search-filter", "text/html", (req, res) -> {

            Map<String, Object> attributes = new HashMap<>();

            return new ModelAndView(attributes, "search-filter.ftl");
        }, new FreeMarkerEngine(cf));

        Spark.get("/reden", "text/html", (req, res) -> {

            Map<String, Object> attributes = new HashMap<>();

            return new ModelAndView(attributes, "reden.ftl");
        }, new FreeMarkerEngine(cf));

        Spark.get("/diagrams", "text/html", (req, res) -> {

            Map<String, Object> attributes = new HashMap<>();
            attributes.put("title", "Diagrams");

            return new ModelAndView(attributes, "d3-diagrams.ftl");
        }, new FreeMarkerEngine(cf));

        Spark.get("/administration", "text/html", (req, res) -> {

            Map<String, Object> attributes = new HashMap<>();

            return new ModelAndView(attributes, "administration.ftl");
        }, new FreeMarkerEngine(cf));

        Spark.get("/edit-export", "text/html", (req, res) -> {

            Map<String, Object> attributes = new HashMap<>();

            return new ModelAndView(attributes, "edit-export.ftl");
        }, new FreeMarkerEngine(cf));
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
