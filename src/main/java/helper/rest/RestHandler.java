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
        this.dataManager = dataManager;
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

        Spark.redirect.get("/", "/html/home");

        Spark.get("/home", "text/html", (req, res) -> {

            Map<String, Object> attributes = new HashMap<>();
            attributes.put("title", "Parliament Browser");
            attributes.put("author", "na raz dva");

            return new ModelAndView(attributes, "index.ftl");
        }, new FreeMarkerEngine(cf));

        Spark.get("/settings", "text/html", (req, res) -> {

            Map<String, Object> attributes = new HashMap<>();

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

        Spark.post("/login", (req, res) -> {
            // Authentication logic here
            return null;
        });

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

        Spark.post("/export/latex", (req, res) -> {
            // Logic to export debates to LaTeX
            return null;
        });

        Spark.get("/export/preview/:id", (req, res) -> {
            // Logic to generate and return a preview of the export
            return null;
        });
    }

    @Override
    public List<Map<String, Object>> getStammdaten() {
        return null;
    }

    @Override
    public List<Map<String, Object>> getReden() {
        return null;
    }
}
