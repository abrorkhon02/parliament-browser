package helper.rest;

import com.google.gson.Gson;
import com.mongodb.client.*;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.Aggregates;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Projections;
import com.mongodb.lang.Nullable;
import data.api.RestHandlerInterface;
import data.impl.AbgeordnetenImpl;
import data.impl.RedeImpl;
import data.impl.SitzungImpl;
import data.impl.UserImpl;
import data.types.UserRole;
import database.MongoDBConnectionHandler;
import database.MongoDBDataManager;
import de.tudarmstadt.ukp.dkpro.core.api.syntax.type.chunk.O;
import freemarker.template.Configuration;
import helper.nlp.NLPHandler;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.texttechnologylab.project.data.Rede;
import spark.*;
import spark.template.freemarker.FreeMarkerEngine;
import com.google.gson.Gson;

import javax.print.Doc;
import java.io.BufferedReader;
import java.io.File;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import java.util.*;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static helper.RoleChecker.hasRole;
import static spark.Spark.*;

public class RestHandler implements RestHandlerInterface {

    private static final Gson gson = new Gson();
    private static Configuration cf = Configuration.getDefaultConfiguration();
    private MongoDBDataManager dataManager;
    private NLPHandler nlpHandler;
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
        this.nlpHandler = new NLPHandler(dataManager);
        Spark.port(8080);
        Spark.init();
        setupFreeMarker();
    }

    @Override
    public void setupFreeMarker() throws Exception {
        cf.setDirectoryForTemplateLoading(new File("src/main/resources/templates/"));

        Spark.redirect.get("/", "/login");

        Spark.get("/home", "text/html", (req, res) -> {
            Map<String, Object> model = new HashMap<>();
            return getModelAndViewWithSession(model, req, "index.ftl");
        }, new FreeMarkerEngine(cf));

        Spark.get("/dashboard", "text/html", (req, res) -> {

            Map<String, Object> attributes = new HashMap<>();
            Map<String, Object> model = new HashMap<>();
            model.put("speechDataJson", gson.toJson(fetchSpeechCountBySpeaker()));
            model.put("sentimentDataJson", gson.toJson(fetchSentimentsFromDB(null)));
            model.put("namedEntitiesDataJson", gson.toJson(fetchNamedEntitiesFromDB(null)));

            return getModelAndViewWithSession(model, req, "dashboard.ftl");
        }, new FreeMarkerEngine(cf));

        get("/speechesByDate", (req, res) -> {
            String startDate = req.queryParams("start");
            String endDate = req.queryParams("end");
            Map<String, Long> speechesData = fetchSpeechCountByDate(startDate, endDate);
            res.type("application/json");
            System.out.println(gson.toJson(speechesData));
            return gson.toJson(speechesData);
        });

        get("/sentimentsByDate", (req, res) -> {
            String startDate = req.queryParams("start");
            String endDate = req.queryParams("end");
            Map<String, Long> speechesByDate = fetchSpeechCountByDate(startDate, endDate);
            List<String> speechIds = new ArrayList<>(speechesByDate.keySet());

            List<Map<String, Object>> radarChartData = fetchSentimentsFromDB(speechIds);
            res.type("application/json");
            System.out.println(gson.toJson(radarChartData));
            return gson.toJson(radarChartData);
        });

        get("/namedEntitiesByDate", (req, res) -> {
            String startDate = req.queryParams("start");
            String endDate = req.queryParams("end");
            Map<String, Long> speechesByDate = fetchSpeechCountByDate(startDate, endDate);
            List<String> speechIds = new ArrayList<>(speechesByDate.keySet());

            List<Map<String, Object>> bubbleChartData = fetchNamedEntitiesFromDB(speechIds);
            res.type("application/json");
            System.out.println(gson.toJson(bubbleChartData));
            return gson.toJson(bubbleChartData);
        });

        Spark.get("/abgeordnete", "text/html", (req, res) -> {
            int page = 1;
            int limit = 10; // Default limit or you can make this configurable

            // Try to parse page and limit from the request if they're provided
            try {
                page = Integer.parseInt(req.queryParams("page"));
            } catch (NumberFormatException e) {
                // log error or keep the page at default
            }

            try {
                limit = Integer.parseInt(req.queryParams("limit"));
            } catch (NumberFormatException e) {
                // log error or keep the limit at default
            }

            List<Map<String, Object>> abgeordneteData = getStammdaten(page, limit);
            Map<String, Object> model = new HashMap<>();
            model.put("abgeordneteData", abgeordneteData);
            model.put("currentPage", page);
            model.put("limit", limit);

            return getModelAndViewWithSession(model, req, "abgeordnete.ftl");
        }, new FreeMarkerEngine(cf));

        get("/abgeordneteData", (req, res) -> {
            int page = 1;
            int limit = 10; // Default limit or you can make this configurable

            // Try to parse page and limit from the request if they're provided
            try {
                page = Integer.parseInt(req.queryParams("page"));
            } catch (NumberFormatException e) {
                // log error or keep the page at default
            }

            try {
                limit = Integer.parseInt(req.queryParams("limit"));
            } catch (NumberFormatException e) {
                // log error or keep the limit at default
            }

            List<Map<String, Object>> abgeordneteData = getStammdaten(page, limit);
            res.type("application/json");
            return gson.toJson(abgeordneteData);
        });

        Spark.get("/searchAbgeordnete", "text/html", (req, res) -> {

            String searchTerm = req.queryParams("search");
            List<Map<String, Object>> searchResults = searchAbgeordnete(searchTerm);
            Map<String, Object> attributes = new HashMap<>();

            attributes.put("searchResults", searchResults);

            return new ModelAndView(attributes, "reden.ftl");
        }, new FreeMarkerEngine(cf));

        Spark.get("/reden", "text/html", (req, res) -> {
            Map<String, Object> attributes = new HashMap<>();
            List<Document> sitzungsDocsList = dataManager.getSitzungen();
            List<SitzungImpl> sitzungList = convertDocToSitzung(sitzungsDocsList);
            attributes.put("sitzungen", sitzungList);
            return getModelAndViewWithSession(attributes, req, "reden.ftl");
        }, new FreeMarkerEngine(cf));

        Spark.get("/sitzungen-dropdown", (req, res) -> {
            List<Document> sitzungenDocs;
            List<SitzungImpl> sitzungen;
            if (req.queryParams("wahlperiode") != null) {
                int wahlperiode = Integer.parseInt(req.queryParams("wahlperiode"));
                sitzungenDocs = dataManager.getSitzungenByWahlperiode(wahlperiode);
                sitzungen = convertDocToSitzung(sitzungenDocs);
            } else {
                sitzungenDocs = dataManager.getSitzungen();
                sitzungen = convertDocToSitzung(sitzungenDocs);
            }
            res.type("application/json");
            return new Gson().toJson(sitzungen);
        });

        Spark.get("/reden/:sitzungsnummer", (req, res) -> {
            String sitzungsnummerParam = req.params(":sitzungsnummer");
            if (sitzungsnummerParam == null || sitzungsnummerParam.isEmpty() || "undefined".equals(sitzungsnummerParam)) {
                res.status(400);
                return "Ungültige Sitzungsnummer in /reden/:sitzungsnummer";
            }
            int sitzungsnummer = Integer.parseInt(sitzungsnummerParam);
            List<Document> redenDocs = dataManager.getRedenBySitzung(sitzungsnummer);
            List<RedeImpl> reden = convertDocsToRede(redenDocs);
            res.type("application/json");
            return new Gson().toJson(reden);
        });

        Spark.get("/rede/:redeId", (req, res) -> {
            String redeId = req.params(":redeId");
            Document redeDoc = dataManager.getRedeById(redeId);
            RedeImpl rede = new RedeImpl(redeDoc);
            String rednerId = rede.getRednerId();
            Document abgeordnetenDoc = dataManager.getAbgeordneterById(rednerId);
            List<Map<String, Object>> nlpSentences = dataManager.getNLPSentencesById(redeId);
            String totalSentiment = dataManager.getTotalSentiment(redeId);
            AbgeordnetenImpl abgeordneter = new AbgeordnetenImpl(abgeordnetenDoc);
            List<Map<String, String>> parsedRede = dataManager.parseRedeMitKommentaren(rede.getTextWithComments());
            rede.setParsedRede(parsedRede);

            Map<String, Object> responseMap = new HashMap<>();
            responseMap.put("rede", rede);
            responseMap.put("abgeordneter", abgeordneter);
            responseMap.put("totalSentiment", totalSentiment);

            res.type("application/json");
            return new Gson().toJson(responseMap);
        });

        Spark.get("/searchReden", "text/html", (req, res) -> {

            String searchTerm = req.queryParams("search");
            List<Map<String, Object>> searchResults = searchSpeechById(searchTerm);
            Map<String, Object> attributes = new HashMap<>();

            attributes.put("searchResults", searchResults);

            return new ModelAndView(attributes, "reden.ftl");
        }, new FreeMarkerEngine(cf));

        //--------------------------------------------------------------------------------------------------------------
        // LOGIN AND USER MANAGEMENT BEGIN
        //--------------------------------------------------------------------------------------------------------------

        Spark.get("/guest-login", (req, res) -> {
            Session session = req.session(true);
            session.attribute("user", "guest");
            session.attribute("role", "GUEST");
            res.redirect("/home");

            return null;
        });

        Spark.get("/login", (req, res) -> {
            Map<String, Object> attributes = new HashMap<>();
            return new ModelAndView(attributes, "login.ftl");
        }, new FreeMarkerEngine(cf));


        post("/login", (Request req, Response res) -> {
            String login = req.queryParams("login");
            String password = req.queryParams("password");

            if (dataManager.authenticateUser(login, password)) {
                Session session = req.session(true);
                session.attribute("user", login);
                String role = dataManager.getUserRole(login);
                session.attribute("role", role);
                if ("GUEST".equals(role)) {
                    res.redirect("/abgeordnete");
                } else {
                    res.redirect("/home");
                }
            } else {
                Map<String, Object> model = new HashMap<>();
                model.put("error", "Invalid login or password.");
                return new ModelAndView(model, "login.ftl");
            }
            return null;
        }, new FreeMarkerEngine(cf));

        Spark.get("/logout", (req, res) -> {
            req.session().removeAttribute("user");
            res.redirect("/login");
            return null;
        });

        Spark.get("/my-profile", (req, res) -> {
            if (hasRole(req, UserRole.GUEST)) {
                halt(403, "Access Denied");
            }
            if (req.session().attribute("user") == null) {
                res.redirect("/login");
                return null;
            }
            Map<String, Object> model = new HashMap<>();

            String error = req.session().attribute("error");
            if (error != null) {
                model.put("error", error);
                req.session().removeAttribute("error");
            }
            String success = req.session().attribute("success");
            if (success != null) {
                model.put("success", success);
                req.session().removeAttribute("success");
            }
            return getModelAndViewWithSession(model, req, "myProfile.ftl");

        }, new FreeMarkerEngine(cf));


        Spark.post("/change-password", (req, res) -> {
            String currentPassword = req.queryParams("currentPassword");
            String newPassword = req.queryParams("newPassword");
            String confirmPassword = req.queryParams("confirmPassword");

            Map<String, Object> model = new HashMap<>();
            String user = req.session().attribute("user");

            if (!newPassword.equals(confirmPassword)) {
                model.put("error", "New passwords do not match.");
                return  getModelAndViewWithSession(model, req, "myProfile.ftl");
            }

            if (currentPassword.equals(newPassword)) {
                model.put("error", "New password cannot be the same as the current password.");
                return getModelAndViewWithSession(model, req, "myProfile.ftl");
            }

            boolean passwordChanged = dataManager.changeUserPassword(user, currentPassword, newPassword);

            if (passwordChanged) {
                req.session().attribute("success", "Password successfully changed.");
                res.redirect("/my-profile");
            } else {
                model.put("error", "Current password is incorrect.");
                return getModelAndViewWithSession(model, req, "myProfile.ftl");
            }

            return null;
        }, new FreeMarkerEngine(cf));


        post("/user-add", (req, res) -> {
            String login = req.queryParams("login");
            String password = req.queryParams("password");
            String role = req.queryParams("role");

            if (login != null && !login.isEmpty() && password != null && !password.isEmpty() && role != null && !role.isEmpty()) {
                boolean userCreated = dataManager.createUser(login, password, role);
                if (userCreated) {
                    req.session().attribute("success", "User successfully added.");
                    res.redirect("/manage-users");
                } else {
                    req.session().attribute("error", "User with login '" + login + "' already exists.");
                    res.redirect("/create-user");
                }
            } else {
                res.status(400);
                req.session().attribute("error", "Invalid login, password, or role.");
                res.redirect("/create-user");
            }
            return null;
        }, new FreeMarkerEngine(cf));


        Spark.get("/create-user", (req, res) -> {
            Map<String, Object> attributes = new HashMap<>();
            return new ModelAndView(attributes, "createUser.ftl");
        }, new FreeMarkerEngine(cf));


        Spark.get("/manage-users", (req, res) -> {
            if (req.session().attribute("user") == null) {
                res.redirect("/login");
                return null;
            }
            if (!hasRole(req, UserRole.ADMIN)) {
                halt(403, "Access Denied");
            }
            List<UserImpl> users = dataManager.getAllUsers();
            Map<String, Object> model = new HashMap<>();
            model.put("users", users);
            String successMessage = req.session().attribute("success");
            if (successMessage != null) {
                model.put("success", successMessage);
                req.session().removeAttribute("success");
            }
            String errorMessage = req.session().attribute("error");
            if (errorMessage != null) {
                model.put("error", errorMessage);
                req.session().removeAttribute("error");
            }
            return getModelAndViewWithSession(model, req, "manageUsers.ftl");
        }, new FreeMarkerEngine(cf));

        post("admin/add-user", (req, res) -> {
            if (!hasRole(req, UserRole.ADMIN)) {
                halt(403, "Access Denied");
            }
            String login = req.queryParams("login");
            String password = req.queryParams("password");
            String role = req.queryParams("role");

            boolean userAdded = dataManager.addUser(login, password, role);
            if (userAdded) {
                res.redirect("/manage-users");
            } else {
                req.session().attribute("error", "Failed to add user.");
                res.redirect("/add-user-form");
            }
            return null;
        });

        post("/admin/update-user/:id", (req, res) -> {
            if (!hasRole(req, UserRole.ADMIN)) {
                halt(403, "Access Denied");
            }
            String userId = req.params(":id");
            String login = req.queryParams("login");
            String password = req.queryParams("password");
            String role = req.queryParams("role");

            boolean userUpdated = dataManager.updateUser(userId, login, password, role);
            if (userUpdated) {
                req.session().attribute("success", "User updated successfully.");
                res.redirect("/manage-users");
            } else {
                req.session().attribute("error", "Failed to update user.");
                res.redirect("/edit-user-form/" + userId);
            }
            return null;
        });

        post("admin/delete-user/:id", (req, res) -> {
            if (!hasRole(req, UserRole.ADMIN)) {
                halt(403, "Access Denied");
            }
            String userId = req.params(":id");

            boolean userDeleted = dataManager.deleteUser(userId);
            if (userDeleted) {
                req.session().attribute("success", "User successfully deleted.");
                res.redirect("/manage-users");
            } else {
                req.session().attribute("error", "Failed to delete user.");
                res.redirect("/manage-users");
            }
            return null;
        });

        //--------------------------------------------------------------------------------------------------------------
        // LOGIN AND USER MANAGEMENT END
        //--------------------------------------------------------------------------------------------------------------

        post("/debates-add", (req, res) -> {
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

        Spark.get("/live-latex", (req, res) -> {
            Map<String, Object> model = new HashMap<>();
            return getModelAndViewWithSession(model, req, "liveLatex.ftl");
        }, new FreeMarkerEngine(cf));


        Spark.post("/compile-latex", (req, res) -> {
            String latexCode = req.queryParams("latexCode");

            if (latexCode == null || latexCode.trim().isEmpty()) {
                res.status(400); // Bad request
                return gson.toJson(Collections.singletonMap("error", "No LaTeX code provided."));
            }

            File tempLatexFile = null;
            File pdfFile = null;

            try {
                tempLatexFile = File.createTempFile("latex", ".tex");
                FileUtils.writeStringToFile(tempLatexFile, latexCode, StandardCharsets.UTF_8);

                String osName = System.getProperty("os.name").toLowerCase();
                String[] command;

                if (osName.contains("win")) {
                    command = new String[]{"cmd", "/c", "pdflatex", "-interaction=nonstopmode", "-halt-on-error", "-file-line-error", "-output-directory=" + tempLatexFile.getParent(), tempLatexFile.getAbsolutePath()};
                } else {
                    command = new String[]{"sh", "-c", "pdflatex -interaction=nonstopmode -halt-on-error -file-line-error -output-directory " + tempLatexFile.getParent() + " " + tempLatexFile.getAbsolutePath()};
                }

                ProcessBuilder builder = new ProcessBuilder(command);
                builder.directory(tempLatexFile.getParentFile());
                builder.redirectErrorStream(true);
                Process process = builder.start();

                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                String line;
                StringBuilder output = new StringBuilder();
                while ((line = reader.readLine()) != null) {
                    output.append(line).append(System.lineSeparator());
                }

                int exitCode = process.waitFor();
                if (exitCode == 0) {
                    String pdfFileName = FilenameUtils.getBaseName(tempLatexFile.getName()) + ".pdf";
                    pdfFile = new File(tempLatexFile.getParent(), pdfFileName);
                    res.type("application/pdf");
                    res.header("Content-Disposition", "inline; filename=\"" + pdfFileName + "\"");
                    res.raw().getOutputStream().write(Files.readAllBytes(pdfFile.toPath()));
                    res.raw().getOutputStream().flush();
                } else {
                    String formattedError = formatLaTeXErrorMessage(output.toString());
                    res.status(400); // Bad request
                    return gson.toJson(Collections.singletonMap("error", "Failed to compile LaTeX code: " + formattedError));
                }
            } catch (IOException e) {
                res.status(500); // Internal Server Error
                return gson.toJson(Collections.singletonMap("error", "File operation failed: " + e.getMessage()));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                res.status(500); // Internal Server Error
                return gson.toJson(Collections.singletonMap("error", "The LaTeX compilation process was interrupted: " + e.getMessage()));
            } catch (Exception e) {
                res.status(500); // Internal Server Error
                return gson.toJson(Collections.singletonMap("error", "An unexpected error occurred: " + e.getMessage()));
            } finally {
                if (tempLatexFile != null && tempLatexFile.exists()) {
                    tempLatexFile.delete();
                }
                if (pdfFile != null && pdfFile.exists()) {
                    pdfFile.delete();
                }
            }
            return res.raw();
        });


        post("/export-latex", (req, res) -> {
            // Logic to export debates to LaTeX
            return null;
        });

        Spark.get("/export/preview/:id", (req, res) -> {
            return null;
        });
    }


    private ModelAndView getModelAndViewWithSession(Map<String, Object> model, Request req, String templateName) {
        Session session = req.session(false);
        String user = req.session().attribute("user");
        String role = req.session().attribute("role");

        if (session != null) {
            model.put("user", user != null ? user : "");
        }
        model.put("role", role != null ? role : "Guest");
        return new ModelAndView(model, templateName);
    }

    private String formatLaTeXErrorMessage(String latexOutput) {
        String decodedOutput = latexOutput
                .replace("\\u003d", "=")
                .replace("\\u0026", "&")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\u003c", "<")
                .replace("\\u003e", ">");

        StringBuilder formattedError = new StringBuilder();
        String[] lines = decodedOutput.split(System.lineSeparator());
        for (String line : lines) {
            if (line.startsWith("!")) {
                formattedError.append(line).append("\n");
            } else if (line.contains("l.")) {
                String lineNumber = line.substring(line.indexOf("l.") + 2).split(" ")[0].trim();
                String errorMessage = line.substring(line.indexOf("l.") + 3);
                formattedError.append("Line ").append(lineNumber).append(": ").append(errorMessage).append("\n");
            }
        }
        return formattedError.toString().trim();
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
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("Abgeordnete");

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
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("AbramiData");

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
    public List<Map<String, Object>> getStammdaten(int page, int limit) {
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("Abgeordnete");
        FindIterable<Document> documents = collection.find().skip((page - 1) * limit).limit(limit);
        List<Map<String, Object>> abgeordneteData = new ArrayList<>();

        for (Document doc : documents) {
            Map<String, Object> abgeordneteMap = new HashMap<>();
            abgeordneteMap.put("id", doc.getObjectId("_id").toString());
            abgeordneteMap.put("ID", doc.getString("ID"));// Convert ObjectId to String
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

            // Safely process 'Fraktionen' list
            List<?> fraktionenRaw = doc.getList("Fraktionen", Object.class, Collections.emptyList());
            List<Map<String, Object>> fraktionenList = new ArrayList<>();
            for (Object fraktionObj : fraktionenRaw) {
                if (fraktionObj instanceof Document) {
                    Document fraktionDoc = (Document) fraktionObj;
                    Map<String, Object> fraktionMap = new HashMap<>();
                    fraktionMap.put("name", fraktionDoc.getString("name"));
                    // Add more fields as needed
                    fraktionenList.add(fraktionMap);
                }
            }
            abgeordneteMap.put("fraktionen", fraktionenList);

            // Safely process 'Wahlperioden' list
            List<?> wahlperiodenRaw = doc.getList("Wahlperioden", Object.class, Collections.emptyList());
            List<Map<String, Object>> wahlperiodenList = new ArrayList<>();
            for (Object wpObj : wahlperiodenRaw) {
                if (wpObj instanceof Document) {
                    Document wpDoc = (Document) wpObj;
                    Map<String, Object> wpMap = new HashMap<>();
                    wpMap.put("wp", wpDoc.getInteger("wp"));
                    wpMap.put("von", wpDoc.getDate("von"));
                    wpMap.put("bis", wpDoc.getDate("bis"));
                    wpMap.put("mandatsart", wpDoc.getString("mandatsart"));
                    // Extract and add more nested fields from 'wpDoc' as needed
                    wahlperiodenList.add(wpMap);
                }
            }
            abgeordneteMap.put("wahlperioden", wahlperiodenList);

            abgeordneteData.add(abgeordneteMap);
        }

        return abgeordneteData;
    }

    @Override
    public List<Map<String, Object>> getReden() {
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("AbramiData");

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
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("Reden");
        Map<String, Long> speechCount = new HashMap<>();
        collection.aggregate(
                Arrays.asList(
                        Aggregates.group("$RednerID", Accumulators.sum("count", 1))
                )
        ).forEach((Consumer<? super Document>) doc -> {
            Number count = (Number) doc.get("count"); // Retrieve count as Number
            speechCount.put(doc.getString("_id"), count.longValue()); // Convert to Long and use as the count
        });
        return speechCount;
    }

    public List<Map<String, Object>> fetchNamedEntitiesFromDB(@Nullable List<String> speechIds) {
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("AbramiData");

        Bson filter = speechIds == null ? new Document() : Filters.in("ID", speechIds);
        Bson projectionFields = Projections.fields(Projections.include("ID", "NamedEntities"));

        FindIterable<Document> documents = collection.find(filter).projection(projectionFields);
        List<Map<String, Object>> namedEntitiesData = new ArrayList<>();

        for (Document doc : documents) {
            String id = doc.getString("ID");
            List<String> namedEntities = doc.getList("NamedEntities", String.class);

            Map<String, Object> entitiesMap = new HashMap<>();
            entitiesMap.put("ID", id);
            entitiesMap.put("NamedEntities", namedEntities);

            namedEntitiesData.add(entitiesMap);
        }
        return namedEntitiesData;
    }

    public List<Map<String, Object>> fetchSentimentsFromDB(@Nullable List<String> speechIds) {
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("AbramiData");

        Bson filter = speechIds == null ? new Document() : Filters.in("ID", speechIds);
        Bson projectionFields = Projections.fields(Projections.include("ID", "Sentences.Sentiment"));

        FindIterable<Document> documents = collection.find(filter).projection(projectionFields);
        List<Map<String, Object>> sentimentsData = new ArrayList<>();

        for (Document doc : documents) {
            String id = doc.getString("ID");
            List<Document> sentences = doc.getList("Sentences", Document.class);

            List<Map<String, Object>> sentencesWithSentiment = new ArrayList<>();
            if (sentences != null) {
                for (Document sentenceDoc : sentences) {
                    Map<String, Object> sentenceMap = new HashMap<>();
                    String sentiment = sentenceDoc.getString("Sentiment");
                    if (sentiment != null) { // Check for null to avoid NPE
                        sentenceMap.put("Sentence", sentenceDoc.getString("Sentence"));
                        sentenceMap.put("Sentiment", sentiment);
                        sentencesWithSentiment.add(sentenceMap);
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
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("Reden");

        // Convert startDate and endDate from String to Date
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate startLocalDate = LocalDate.parse(startDate, formatter);
        LocalDate endLocalDate = LocalDate.parse(endDate, formatter).plusDays(1);

        Date start = Date.from(startLocalDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date end = Date.from(endLocalDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

        Bson matchStage = Aggregates.match(
                Filters.and(
                        Filters.gte("Datum", start),
                        Filters.lt("Datum", end)
                )
        );

        Bson groupStage = Aggregates.group("$RednerID", Accumulators.sum("count", 1));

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

    public List<Map<String, Object>> fetchUnsereReden() {
        MongoCollection redenCollection = dataManager.getDatabase().getCollection("Reden");
        FindIterable<Document> redenDocs = redenCollection.find();
        List<Map<String, Object>> redenList = new ArrayList<>();

        for (Document redeDoc : redenDocs) {
            RedeImpl rede = new RedeImpl(redeDoc);
            Map<String, Object> redeMap = new HashMap<>();
            redeMap.put(rede.getId(), rede);
            redenList.add(redeMap);
        }

        return redenList;
    }

    /**
     * Konvertiert docs aus der db in SItzungsinstanzen mit den relevanten Parametern
     * @param sitzungenDocList Sitzungsdocs aus db
     * @return Liste der Instanzen
     */
    public List<SitzungImpl> convertDocToSitzung(List<Document> sitzungenDocList) {
        List<SitzungImpl> sitzungenList = new ArrayList<>();
        for (Document sitzungDoc : sitzungenDocList) {
            SitzungImpl sitzung = new SitzungImpl();
            sitzung.setiSitzungsnummer(sitzungDoc.getInteger("sitzungsNr"));
            sitzung.setiWahlperiode(sitzungDoc.getInteger("wahlPeriode"));
            sitzungenList.add(sitzung);
        }
        return sitzungenList;
    }

    /**
     * Konvertiert die Rede Docs aus der DB zu einer Instanz fürs frontend
     * @param redenDocList Rededocs aus db
     * @return Liste von Redeinstanzen
     */
    public List<RedeImpl> convertDocsToRede(List<Document> redenDocList) {
        List<RedeImpl> redeList = new ArrayList<>();
        for (Document redeDoc : redenDocList) {
            RedeImpl rede = new RedeImpl(redeDoc);
            redeList.add(rede);
        }
        return redeList;
    }

    /**
     * Matcht den entsprechenden Satz aus der nlpSentence Liste und gibt das Sentiment
     *
     * @param sentence gesuchter Sentence
     * @param nlpSentences Sentimentliste
     * @return Map mit Satz und Sentiment
     */
    private Map<String, Object> matchNLPSentence (String sentence, List<Map<String, Object>> nlpSentences) {
        Map<String, Object> matchingSentence = null;
        for (Map<String, Object> nlpSentence : nlpSentences) {
            if (sentence.equals(nlpSentence.get("Sentence"))) {
                matchingSentence = nlpSentence;
                break;
            }
        }
        return matchingSentence;
    }
}
