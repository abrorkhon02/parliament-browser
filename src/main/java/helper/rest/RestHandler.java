package helper.rest;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.mongodb.client.*;
import com.mongodb.client.model.*;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;

import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import com.mongodb.lang.Nullable;
import data.api.RestHandlerInterface;
import data.impl.*;
import data.importing.RedenImport;
import data.importing.RedenScraper;
import database.MongoDBConnectionHandler;
import database.MongoDBDataManager;
import freemarker.template.Configuration;
import helper.ProgressTracker;
import helper.RoleChecker;
import helper.nlp.NLPHandler;
import latex.LatexExporter;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import spark.*;
import spark.template.freemarker.FreeMarkerEngine;
import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import static helper.RoleChecker.hasFeature;
import static helper.RoleChecker.hasRole;
import static spark.Spark.*;

/**
 * RestHandler implementiert das RestHandlerInterface und dient zur Verarbeitung von REST-Anfragen.
 *
 * Diese Klasse initialisiert den Datenmanager, den NLP-Handler und konfiguriert Spark.
 * Sie stellt auch Methoden zum Abrufen von Daten und zur Konfiguration von Routen bereit.
 *
 * @author Abrorkhon Azimov, Noah Stein, Kai Zhang
 */
public class RestHandler implements RestHandlerInterface {

    private static final Gson gson = new Gson();
    private static Configuration cf = Configuration.getDefaultConfiguration();
    private MongoDBDataManager dataManager;
    private NLPHandler nlpHandler;
    private MongoCollection<Document> abgeordnetenCollection;
    private ProgressTracker progressTracker;
    private volatile boolean isLoading = true;


    /**
     * Initialisiert den RestHandler mit dem Datenmanager.
     *
     * @param dataManager Der Datenmanager für die Datenbankverbindung
     * @throws Exception Wenn ein Fehler beim Initialisieren auftritt
     * @author Kai Zhang
     */
    @Override
    public void init(MongoDBDataManager dataManager) throws Exception {
        MongoDBConnectionHandler connectionHandler =  new MongoDBConnectionHandler();
        this.abgeordnetenCollection = connectionHandler.getAbgeordnetenCollection();
        this.dataManager = dataManager;
        RoleChecker.init(dataManager);
        this.nlpHandler = new NLPHandler(dataManager);
        Spark.port(8080);
        Spark.init();
        setupFreeMarker();
    }

    /**
     * Konfiguriert FreeMarker für die Verwendung von Vorlagen.
     * @author Kai Zhang
     * @throws Exception Wenn ein Fehler beim Konfigurieren auftritt
     */
    @Override
    public void setupFreeMarker() throws Exception {
        /**
         * @author Kai Zhang
         * */
        cf.setDirectoryForTemplateLoading(new File("src/main/resources/templates/"));

        Spark.redirect.get("/", "/login");

        Spark.get("/home", "text/html", (req, res) -> {
            Map<String, Object> model = new HashMap<>();
            return getModelAndViewWithSession(model, req, "index.ftl");
        }, new FreeMarkerEngine(cf));

        /**
         * @author Kai Zhang
         * */
        Spark.get("/dashboard", "text/html", (req, res) -> {

            Map<String, Object> model = new HashMap<>();
            model.put("speechDataJson", gson.toJson(fetchSpeechCountBySpeakerAndImage()));
            model.put("sentimentDataJson", gson.toJson(fetchSentimentsFromDB(null, null)));
            model.put("namedEntitiesDataJson", gson.toJson(fetchNamedEntitiesFromDB(null, null)));
            model.put("posDataJson", gson.toJson(fetchPOSData(null, null)));
            model.put("categoryDataJson",gson.toJson(fetchCategoryDataForSunburst(null, null)));
            return getModelAndViewWithSession(model, req, "dashboard.ftl");
        }, new FreeMarkerEngine(cf));

        /**
         * @author Kai Zhang
         * */
        get("/speechesByDate", (req, res) -> {
            String startDate = req.queryParams("start");
            String endDate = req.queryParams("end");
            Map<String, Long> speechesData = fetchSpeechCountByDate(startDate, endDate);
            res.type("application/json");

            return gson.toJson(speechesData);
        });

        /**
         * @author Kai Zhang
         * */
        get("/sentimentsByDate", (req, res) -> {
            String startDate = req.queryParams("start");
            String endDate = req.queryParams("end");

            List<Map<String, Object>> radarChartData = fetchSentimentsFromDB(startDate, endDate);
            res.type("application/json");

            return gson.toJson(radarChartData);
        });

        /**
         * @author Kai Zhang
         * */
        get("/namedEntitiesByDate", (req, res) -> {
            String startDate = req.queryParams("start");
            String endDate = req.queryParams("end");

            List<Map<String, Object>> bubbleChartData = fetchNamedEntitiesFromDB(startDate, endDate);
            res.type("application/json");

            return gson.toJson(bubbleChartData);
        });

        /**
         * @author Kai Zhang
         * */
        get("/posByDate", (req, res) -> {
            String startDate = req.queryParams("start");
            String endDate = req.queryParams("end");

            List<Document> posChartData = fetchPOSData(startDate, endDate);
            res.type("application/json");

            return gson.toJson(posChartData);
        });

        /**
         * @author Kai Zhang
         * */
        get("/categoryByDate", (req, res) -> {
            String startDate = req.queryParams("start");
            String endDate = req.queryParams("end");

            String categoryChartData = fetchCategoryDataForSunburst(startDate, endDate);
            res.type("application/json");

            return gson.toJson(categoryChartData);
        });

        /**
         * @author Kai Zhang
         * */
        Spark.get("/abgeordnete", "text/html", (req, res) -> {
            int page = 1;
            int limit = 10;

            try {
                page = Integer.parseInt(req.queryParams("page"));
            } catch (NumberFormatException e) {

            }

            try {
                limit = Integer.parseInt(req.queryParams("limit"));
            } catch (NumberFormatException e) {

            }

            List<Map<String, Object>> abgeordneteData = getStammdaten(page, limit);
            Map<String, Object> model = new HashMap<>();
            model.put("abgeordneteData", abgeordneteData);
            model.put("currentPage", page);
            model.put("limit", limit);

            return getModelAndViewWithSession(model, req, "abgeordnete.ftl");
        }, new FreeMarkerEngine(cf));

        /**
         * @author Kai Zhang
         * */
        get("/abgeordneteData", (req, res) -> {
            int page = 1;
            int limit = 10;

            try {
                page = Integer.parseInt(req.queryParams("page"));
            } catch (NumberFormatException e) {

            }

            try {
                limit = Integer.parseInt(req.queryParams("limit"));
            } catch (NumberFormatException e) {

            }

            List<Map<String, Object>> abgeordneteData = getStammdaten(page, limit);
            res.type("application/json");
            return gson.toJson(abgeordneteData);
        });

        /**
         * @author Abrorkhon Azimov
         * */
        get("/searchGeneric", "application/json", (req, res) -> {
            String searchTerm = req.queryParams("search");
            List<Map<String, Object>> abgeordneteResults = searchAbgeordnete(searchTerm);
            List<Map<String, Object>> speechResults = searchSpeeches(searchTerm);

            Map<String, Object> combinedResults = new HashMap<>();
            combinedResults.put("abgeordnete", abgeordneteResults);
            combinedResults.put("speeches", speechResults);

            res.type("application/json");
            return gson.toJson(combinedResults);
        });

        /**
         * @author Abrorkhon Azimov
         * */
        get("/searchResults", (req, res) -> {
            Map<String, Object> model = new HashMap<>();
            Map<String, Object> data = new HashMap<>();
            String searchTerm = req.queryParams("search");

            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                List<Map<String, Object>> abgeordneteResults = searchAbgeordnete(searchTerm);
                List<Map<String, Object>> speechResults = searchSpeeches(searchTerm);

                model.put("abgeordnete", abgeordneteResults);
                model.put("speeches", speechResults);
                model.put("data", data);
            }

            return getModelAndViewWithSession(model, req, "search.ftl");
        }, new FreeMarkerEngine(cf));

        /**
         * Sparkroute für die Reden
         * @author Noah Stein
         */
        Spark.get("/reden", "text/html", (req, res) -> {
            Map<String, Object> attributes = new HashMap<>();
            List<Document> sitzungsDocsList = dataManager.getSitzungen();
            List<SitzungImpl> sitzungList = convertDocToSitzung(sitzungsDocsList);
            attributes.put("sitzungen", sitzungList);
            return getModelAndViewWithSession(attributes, req, "reden.ftl");
        }, new FreeMarkerEngine(cf));

        /**
         * Sparkroute für das Sitzungsdropdown
         * @author Noah Stein
         */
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

        /**
         * Sparkroute für die Reden nach SItzungsnummer
         * @author Noah Stein
         */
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

        /**
         * Sparkroute für die Reden nach redeID
         * @author Noah Stein
         */
        Spark.get("/rede/:redeId", (req, res) -> {
            String redeId = req.params(":redeId");
            Document redeDoc = dataManager.getRedeById(redeId);
            RedeImpl rede = new RedeImpl(redeDoc);
            String rednerId = rede.getRednerId();
            Document abgeordnetenDoc = dataManager.getAbgeordneterById(rednerId);
            List<Map<String, Object>> nlpSentences = dataManager.getNLPSentencesById(redeId);
            String totalSentiment = dataManager.getTotalSentiment(redeId);
            AbgeordnetenImpl abgeordneter = null;
            if (abgeordnetenDoc != null) {
                abgeordneter = new AbgeordnetenImpl(abgeordnetenDoc);
            }
            List<Map<String, String>> parsedRede = dataManager.parseRedeMitKommentaren(rede.getTextWithComments());
            List<Map<String, Object>> parsedRedeWithSentiments = addSentimentToRede(parsedRede, nlpSentences);
            rede.setParsedRede(parsedRedeWithSentiments);

            Map<String, Object> responseMap = new HashMap<>();
            responseMap.put("rede", rede);
            responseMap.put("abgeordneter", abgeordneter);
            responseMap.put("totalSentiment", totalSentiment);
            responseMap.put("parsedRedeWithSentiments", parsedRedeWithSentiments);

            res.type("application/json");
            return new Gson().toJson(responseMap);
        });

        /**
         * @author Abrorkhon Azimov
         * */
        post("/create-speech", (req, res) -> {
            if (!hasFeature(req, "ADD_SPEECH")) {
                res.status(500);
                return "You don't have enough rights for this action";
            }
            res.type("application/json");

            JsonObject requestBody = JsonParser.parseString(req.body()).getAsJsonObject();

            SimpleDateFormat isoDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ENGLISH);
            isoDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

            Date datum = null;
            try {
                datum = isoDateFormat.parse(requestBody.get("Datum").getAsString());
            } catch (ParseException e) {
                res.status(400);
                return "{\"error\": \"Invalid date format.\"}";
            }

            boolean creationSuccess = dataManager.createNewSpeech(
                    requestBody.get("ID").getAsString(),
                    requestBody.get("RednerID").getAsString(),
                    datum,
                    requestBody.get("Text").getAsString(),
                    requestBody.get("TextWithComments").getAsString(),
                    requestBody.get("sitzungsnummer").getAsInt(),
                    requestBody.get("wahlperiode").getAsInt(),
                    requestBody.get("tagesordnungspunkt").getAsString(),
                    new Gson().fromJson(requestBody.get("kommentare"), new TypeToken<List<String>>() {}.getType())
            );

            if (creationSuccess) {
                return "{\"message\": \"Speech created successfully.\"}";
            } else {
                res.status(500);
                return "{\"error\": \"Failed to create a new speech.\"}";
            }
        });

        /**
         * @author Abrorkhon Azimov
         * */
        Spark.put("/update-speech/:speechId", (req, res) -> {
            if (!hasFeature(req, "EDIT_SPEECH")) {
                res.status(500);
                return "You don't have enough rights for this action";
            }

            String speechId = req.params(":speechId");
            JsonObject requestBody = JsonParser.parseString(req.body()).getAsJsonObject();
            String updatedText = requestBody.get("updatedText").getAsString();


            boolean updateSuccess = dataManager.updateSpeechTextById(speechId, updatedText);

            if (updateSuccess) {
                res.type("application/json");
                return "{\"message\": \"Speech updated successfully.\"}";
            } else {
                res.status(500);
                return "{\"error\": \"Failed to update speech.\"}";
            }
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
        //         /**
        //         * @author Abrorkhon Azimov
        //         * */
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
            if (!hasFeature(req, "ACCESS_MY_PROFILE")) {
                res.redirect("/access-denied");
                halt();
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
                    res.redirect("/login");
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
            boolean hasAccess = hasFeature(req, "MANAGE_USERS")
                    || hasFeature(req, "MANAGE_RIGHTS")
                    || hasRole(req, "ADMIN");

            if (!hasAccess) {
                res.redirect("/access-denied");
                halt();
            }

            List<UserImpl> users = dataManager.getAllUsers();
            List<RoleFeaturesImpl> rolesWithFeatures = dataManager.getRolesWithFeatures();
            List<FeaturesImpl> features = dataManager.getAllFeatures();

            Map<String, Object> model = new HashMap<>();
            model.put("users", users);
            model.put("canManageRights", hasFeature(req, "MANAGE_RIGHTS") || hasRole(req, "ADMIN"));
            model.put("roles", rolesWithFeatures);
            model.put("features", features);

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
            if (!hasFeature(req, "MANAGE_USERS")) {
                req.session().attribute("error", "You don't have enough permission for this action.");
                res.redirect("/manage-users");
                halt();
            }
            String login = req.queryParams("login");
            String password = req.queryParams("password");
            String role = req.queryParams("role");

            boolean userAdded = dataManager.addUser(login, password, role);
            if (userAdded) {
                req.session().attribute("success", "User added successfully.");
                res.redirect("/manage-users");
            } else {
                req.session().attribute("error", "Failed to add user.");
                res.redirect("/manage-users");
            }
            return null;
        });

        post("admin/update-user/:id", (req, res) -> {
            if (!hasFeature(req, "MANAGE_USERS")) {
                req.session().attribute("error", "You don't have enough permission for this action.");
                res.redirect("/manage-users");
                halt();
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
            if (!hasFeature(req, "MANAGE_USERS")) {
                req.session().attribute("error", "You don't have enough permission for this action.");
                res.redirect("/manage-users");
                halt();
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

        post("/update-feature-role", (req, res) -> {
            if (!hasFeature(req, "MANAGE_RIGHTS")) {
                req.session().attribute("error", "You don't have enough permission for this action.");
                res.redirect("/manage-users");
                halt();
            }
            JsonObject jsonObject = JsonParser.parseString(req.body()).getAsJsonObject();
            String role = jsonObject.get("role").getAsString();
            String featureName = jsonObject.get("featureName").getAsString();
            boolean isChecked = jsonObject.get("isChecked").getAsBoolean();

            boolean success = updateRoleFeatures(role, featureName, isChecked);

            res.type("application/json");
            if (success) {
                return "{\"message\": \"Role-feature updated successfully.\"}";
            } else {
                res.status(400);
                return "{\"error\": \"Failed to update role-feature.\"}";
            }
        });
        //--------------------------------------------------------------------------------------------------------------
        // LOGIN AND USER MANAGEMENT END
        //         /**
        //         * @author Abrorkhon Azimov
        //         * */
        //--------------------------------------------------------------------------------------------------------------

         /**
         * @author Abrorkhon Azimov
         * */
        get("/access-denied", (req, res) -> {
            Map<String, Object> model = new HashMap<>();
            model.put("loginUrl", "/login");
            model.put("homeUrl", "/home");
            return new ModelAndView(model, "accessDenied.ftl");
        }, new FreeMarkerEngine(cf));


        //--------------------------------------------------------------------------------------------------------------
        // SPEAKERS MANAGEMENT BEGIN
        //         /**
        //         * @author Abrorkhon Azimov
        //         * */
        //--------------------------------------------------------------------------------------------------------------

        Spark.get("/get-speakers", (req, res) -> {
            if (req.session().attribute("user") == null) {
                res.redirect("/login");
                return null;
            }
            boolean hasAccess = hasFeature(req, "MANAGE_DEPUTIES") ||
                    hasFeature(req, "DELETE_DEPUTIES");

            if (!hasAccess) {
                res.redirect("/access-denied");
                halt();
            }

            int limit = 10;
            try {
                limit = Integer.parseInt(req.queryParams("limit"));
            } catch (NumberFormatException | NullPointerException ignored) {}
            List<Map<String, Object>> speakersData = getSpeakers(1, limit);
            res.type("application/json");
            return gson.toJson(speakersData);
        });

        Spark.get("/manage-speakers", (req, res) -> {
            if (req.session().attribute("user") == null) {
                res.redirect("/login");
                return null;
            }

            boolean hasAccess = hasFeature(req, "CREATE_DEPUTY") ||
                    hasFeature(req, "MANAGE_DEPUTIES") ||
                    hasFeature(req, "DELETE_DEPUTIES");

            if (!hasAccess) {
                res.redirect("/access-denied");
                halt();
            }

            Map<String, Object> model = new HashMap<>();
            return getModelAndViewWithSession(model, req, "manageSpeakers.ftl");
        }, new FreeMarkerEngine(cf));


        Spark.post("/speakers-add", (req, res) -> {
            if (!hasFeature(req, "CREATE_DEPUTY")) {
                res.status(400);
                halt();
            }
            Map<String, Object> newSpeakerData = gson.fromJson(req.body(), Map.class);
            boolean success = addSpeaker(newSpeakerData);
            res.status(success ? 201 : 400);
            return gson.toJson(Collections.singletonMap("success", success));
        });

        Spark.post("/speakers-update/:id", (req, res) -> {
            if (!hasFeature(req, "MANAGE_DEPUTIES")) {
                res.status(400);
                res.redirect("/manage-speakers");
                halt();
            }
            String id = req.params(":id");
            Map<String, Object> updateData = gson.fromJson(req.body(), Map.class);
            boolean success = updateSpeaker(id, updateData);
            res.status(success ? 200 : 400);
            return gson.toJson(Collections.singletonMap("success", success));
        });

        Spark.post("/speakers-delete/:id", (req, res) -> {
            if (!hasFeature(req, "DELETE_DEPUTIES")) {
                res.status(400);
                res.redirect("/manage-speakers");
                halt();
            }
            String id = req.params(":id");
            boolean success = deleteSpeaker(id);
            res.status(success ? 200 : 400);
            return gson.toJson(Collections.singletonMap("success", success));
        });

        //--------------------------------------------------------------------------------------------------------------
        // SPEAKERS MANAGEMENT END
        //         /**
        //         * @author Abrorkhon Azimov
        //         * */
        //--------------------------------------------------------------------------------------------------------------

        //--------------------------------------------------------------------------------------------------------------
        // MANUELLE NACHLADEN DER PROTOKOLLE BEGIN
        //         /**
        //         * @author Abrorkhon Azimov
        //         * */
        //--------------------------------------------------------------------------------------------------------------


        Spark.get("/loadSpeeches", (req, res) -> {
            Map<String, Object> model = new HashMap<>();
            return getModelAndViewWithSession(model, req, "loadSpeeches.ftl");
        }, new FreeMarkerEngine(cf));


        Spark.get("/check-and-load-new-protocols", new Route() {
            @Override
            public Object handle(Request req, Response res) throws Exception {
                progressTracker = new ProgressTracker(100);
                new Thread(() -> {
                    try {
                        isLoading = true;

                        // FOR TESTING PURPOSES. IF THERE ARE NO MORE NEW PROTOCOLS. USE THE VARIABLES BELOW FOR TESTING THE LOADING OUT:
                        // MongoCollection<Document> sitzungenCollection = dataManager.getDatabase().getCollection("sitzungen_protokolle_nachladen_test");
                        // long existingProtocolCount = 393;

                        MongoCollection<Document> sitzungenCollection = dataManager.getDatabase().getCollection("Sitzungen");
                        long existingProtocolCount = sitzungenCollection.countDocuments();

                        String url20 = "https://www.bundestag.de/ajax/filterlist/de/services/opendata/866354-866354";
                        String url19 = "https://www.bundestag.de/ajax/filterlist/de/services/opendata/543410-543410";

                        List<String> xmlLinkList20 = RedenScraper.bundestagXmlLinkScraper(url20);
                        List<String> xmlLinkList19 = RedenScraper.bundestagXmlLinkScraper(url19);

                        int bundestagProtocolsCount = xmlLinkList20.size() + xmlLinkList19.size();
                        int newProtocolsCount = bundestagProtocolsCount - (int) existingProtocolCount;
                        progressTracker.setTotal(newProtocolsCount);

                        List<String> newProtocolsUrls = RedenScraper.bundestagXmlLinkScraperUpdate(url20, (int) existingProtocolCount);

                        RedenImport redenImport = new RedenImport();
                        for (int i = 0; i < newProtocolsUrls.size(); i++) {
                            if (!isLoading) {
                                break;
                            }
                            redenImport.importReden(Collections.singletonList(newProtocolsUrls.get(i)));
                            progressTracker.updateProgress(i + 1);

                            // Insert parsed sitzungen into the MongoDB collection
                            for (SitzungImpl sitzung : redenImport.getSitzungList()) {
                                Document sitzungDoc = sitzung.toDoc();

                                // FOR TESTING PURPOSES. IF THERE ARE NO MORE NEW PROTOCOLS. USE THE VARIABLES BELOW FOR TESTING THE LOADING OUT:
                                // dataManager.getDatabase().getCollection("sitzungen_protokolle_nachladen_test").insertOne(sitzungDoc);

                                dataManager.getDatabase().getCollection("Sitzungen").insertOne(sitzungDoc);
                            }
                            // Insert parsed speeches into the MongoDB collection
                            for (RedeImpl rede : redenImport.getRedeList()) {
                                Document redeDoc = rede.toDoc();

                                // FOR TESTING PURPOSES. IF THERE ARE NO MORE NEW PROTOCOLS. USE THE VARIABLES BELOW FOR TESTING THE LOADING OUT:
                                // dataManager.getDatabase().getCollection("reden_protokolle_nachladen_test").insertOne(redeDoc);

                               dataManager.getDatabase().getCollection("Reden2").insertOne(redeDoc);
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();

                return progressTracker.getInitialProgressStatus();
            }
        });

        Spark.post("/stop-loading", (req, res) -> {
            isLoading = false;
            return "Loading process is signalled to stop.";
        });

        Spark.get("/protocol-counts", (req, res) -> {
            res.type("application/json");
            long existingProtocolCount = dataManager.getDatabase().getCollection("Sitzungen").countDocuments();
            String url20 = "https://www.bundestag.de/ajax/filterlist/de/services/opendata/866354-866354";
            String url19 = "https://www.bundestag.de/ajax/filterlist/de/services/opendata/543410-543410";

            List<String> xmlLinkList20 = RedenScraper.bundestagXmlLinkScraper(url20);
            List<String> xmlLinkList19 = RedenScraper.bundestagXmlLinkScraper(url19);

            int bundestagProtocolsCount = xmlLinkList20.size() + xmlLinkList19.size();
            int newProtocolsCount = bundestagProtocolsCount - (int) existingProtocolCount;

            Map<String, Long> data = new HashMap<>();
            data.put("existing", existingProtocolCount);
            data.put("new", (long) newProtocolsCount);
            data.put("loadable", (long) newProtocolsCount);

            return data;
        }, new Gson()::toJson);

        Spark.get("/initial-progress", (req, res) -> {
            res.type("application/json");
            return progressTracker != null ? progressTracker.getInitialProgressStatus() : "{}";
        });

        Spark.get("/progress-updates", (req, res) -> {
            res.type("application/json");
            return progressTracker != null ? progressTracker.getProgressStatus() : "{}";
        });

        //--------------------------------------------------------------------------------------------------------------
        // MANUELLE NACHLADEN DER PROTOKOLLE END
        //         /**
        //         * @author Abrorkhon Azimov
        //         * */
        //--------------------------------------------------------------------------------------------------------------

        /**
         * @author Abrorkhon Azimov
         * */
        Spark.get("/live-latex", (req, res) -> {
            Map<String, Object> model = new HashMap<>();
            return getModelAndViewWithSession(model, req, "liveLatex.ftl");
        }, new FreeMarkerEngine(cf));

        /**
         * @author Abrorkhon Azimov
         * */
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

        /**
         * @author Abrorkhon Azimov
         * */
        Spark.get("/export-latex", (req, res) -> {
            try {
                int wahlperiode = Integer.parseInt(req.queryParams("wahlperiode"));
                int sitzungsnummer = Integer.parseInt(req.queryParams("sitzungsnummer"));

                LatexExporter latexExporter = new LatexExporter();
                String exportedFilePath = latexExporter.toTexSitzung(wahlperiode, sitzungsnummer, 999, 999, "outputComplete");

                res.type("application/x-tex");
                res.header("Content-Disposition", "attachment; filename=" + "sitzungsprotokoll_" + sitzungsnummer + ".tex");

                File file = new File(exportedFilePath);
                res.raw().setContentLengthLong(file.length());
                try (InputStream is = new FileInputStream(file)) {
                    org.apache.commons.io.IOUtils.copy(is, res.raw().getOutputStream());
                }
                return res.raw();
            } catch (Exception e) {
                res.status(500);
                return "Error generating LaTeX file: " + e.getMessage();
            }
        });

        /**
         * @author Abrorkhon Azimov
         * */
        Spark.get("/api/latex-content/:wahlperiode/:sitzungsnummer", (req, res) -> {
            try {
                int wahlperiode = Integer.parseInt(req.params(":wahlperiode"));
                int sitzungsnummer = Integer.parseInt(req.params(":sitzungsnummer"));

                LatexExporter latexExporter = new LatexExporter();
                String exportedFilePath = latexExporter.toTexSitzung(wahlperiode, sitzungsnummer, 5, 5, "outPreview");

                File file = new File(exportedFilePath);
                String latexContent = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);

                res.type("text/plain");
                return latexContent;
            } catch (Exception e) {
                res.status(500);
                return "Error retrieving LaTeX content: " + e.getMessage();
            }
        });
    }

    /**
     * Aktualisiert die Features für eine bestimmte Rolle in der Datenbank.
     *
     * @param role         Die Rolle, für die die Features aktualisiert werden sollen
     * @param featureName  Der Name des Features, das aktualisiert werden soll
     * @param isChecked    true, wenn das Feature aktiviert werden soll, sonst false
     * @return             true, wenn die Aktualisierung erfolgreich war, sonst false
     *
     * @author Abrorkhon Azimov
     */
    private boolean updateRoleFeatures(String role, String featureName, boolean isChecked) {
        MongoCollection<Document> roleFeaturesCollection = dataManager.getDatabase().getCollection("role_features");
        Bson updateOperation;
        if (isChecked) {
            updateOperation = Updates.addToSet("features", featureName);
        } else {
            updateOperation = Updates.pull("features", featureName);
        }
        UpdateResult result = roleFeaturesCollection.updateOne(Filters.eq("role", role), updateOperation);
        return result.getModifiedCount() > 0;
    }

    /**
     * Fügt einen neuen Redner zur Datenbank hinzu.
     *
     * @param newSpeakerData Die Daten des neuen Redners
     * @return true, wenn der Redner erfolgreich hinzugefügt wurde, sonst false
     *
     * @author Abrorkhon Azimov
     */
    public boolean addSpeaker(Map<String, Object> newSpeakerData) {
        List<Integer> wahlperiodenList = new ArrayList<>();
        if (newSpeakerData.containsKey("wahlperioden")) {
            List<String> wahlperiodenStrings = (List<String>) newSpeakerData.get("wahlperioden");
            for (String wp : wahlperiodenStrings) {
                try {
                    wahlperiodenList.add(Integer.parseInt(wp));
                } catch (NumberFormatException e) {
                    System.err.println("Invalid Wahlperiode value: " + wp);
                }
            }
        }

        Document newSpeakerDoc = new Document()
                .append("Name", newSpeakerData.getOrDefault("name", ""))
                .append("Vorname", newSpeakerData.getOrDefault("firstName", ""))
                .append("Ortszusatz", "")
                .append("Adelssuffix", "")
                .append("AkadTitel", newSpeakerData.getOrDefault("akademischertitel", ""))
                .append("Anrede", newSpeakerData.getOrDefault("title", ""))
                .append("Geburtsdatum", getDateFromISO8601String((String) newSpeakerData.get("geburtsdatum")))
                .append("Geburtsort", newSpeakerData.getOrDefault("geburtsort", ""))
                .append("Sterbedatum", newSpeakerData.get("sterbedatum").equals("") ? null : getDateFromISO8601String((String) newSpeakerData.get("sterbedatum")))
                .append("Geschlecht", newSpeakerData.getOrDefault("geschlecht", ""))
                .append("Religion", newSpeakerData.getOrDefault("religion", ""))
                .append("Beruf", newSpeakerData.getOrDefault("beruf", ""))
                .append("Vita", newSpeakerData.getOrDefault("vita", ""))
                .append("Partei", newSpeakerData.getOrDefault("partei", ""))
                .append("Fraktionen", Collections.emptyList())
                .append("Wahlperioden", wahlperiodenList)
                .append("Bilder", Collections.emptyList())
                .append("Reden", Collections.emptyList());

        abgeordnetenCollection.insertOne(newSpeakerDoc);
        return true;
    }

    /**
     * Konvertiert einen ISO-8601-String in ein Datum.
     *
     * @param iso8601String Der ISO-8601-String, der konvertiert werden soll
     * @return Das konvertierte Datum oder null, wenn der String ungültig ist
     *
     * @author Abrorkhon Azimov
     */
    private Date getDateFromISO8601String(String iso8601String) {
        if (iso8601String == null || iso8601String.isEmpty()) return null;
        try {
            return Date.from(Instant.parse(iso8601String));
        } catch (DateTimeParseException e) {
            System.err.println("Failed to parse date: " + iso8601String);
            return null;
        }
    }

    /**
     * Aktualisiert die Daten eines Redners in der Datenbank anhand seiner ID mit den angegebenen Aktualisierungsdaten.
     *
     * @param id          Die ID des zu aktualisierenden Redners
     * @param updateData  Die Aktualisierungsdaten für den Redner
     * @return            true, wenn der Redner erfolgreich aktualisiert wurde, sonst false
     * @throws ParseException falls ein Fehler beim Parsen der Daten auftritt
     *
     * @author Abrorkhon Azimov
     */
    public boolean updateSpeaker(String id, Map<String, Object> updateData) throws ParseException {
        Document setData = new Document();
        for (Map.Entry<String, Object> entry : updateData.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if ("geburtsdatum".equals(key) || "sterbedatum".equals(key)) {
                if (value != null && !"".equals(value)) {
                    setData.append(key, new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ").parse((String) value));
                } else {
                    setData.append(key, null);
                }
            } else {
                setData.append(key, value);
            }
        }

        Bson updates = new Document("$set", setData);
        UpdateResult result = abgeordnetenCollection.updateOne(Filters.eq("_id", new ObjectId(id)), updates);
        return result.getMatchedCount() > 0;
    }

    /**
     * Löscht einen Redner anhand seiner ID aus der Datenbank.
     *
     * @param id Die ID des zu löschenden Redners
     * @return true, wenn der Redner erfolgreich gelöscht wurde, sonst false
     *
     * @author Abrorkhon Azimov
     */
    public boolean deleteSpeaker(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }

        DeleteResult result = abgeordnetenCollection.deleteOne(Filters.eq("_id", new ObjectId(id)));
        return result.getDeletedCount() > 0;
    }

    /**
     * Erstellt und gibt ein ModelAndView-Objekt mit einer Session zurück.
     * Wenn eine Session vorhanden ist, werden die Benutzerinformationen und Rollenattribute
     * aus der Session abgerufen und dem Modell hinzugefügt. Andernfalls wird der
     * Benutzer als Gast behandelt und die Rolle auf "GUEST" gesetzt. Die Features, die
     * dem Benutzer basierend auf seiner Rolle zur Verfügung stehen, werden ebenfalls
     * abgerufen und dem Modell hinzugefügt.
     *
     * @param model         Das Modell, das an die Ansicht übergeben wird
     * @param req           Die Anforderung, von der die Session abgerufen wird
     * @param templateName  Der Name des Templates für die Ansicht
     * @return              Das ModelAndView-Objekt mit den entsprechenden Attributen
     *
     * @author Abrorkhon Azimov
     */

    private ModelAndView getModelAndViewWithSession(Map<String, Object> model, Request req, String templateName) {
        Session session = req.session(false);
        String user = (session != null) ? session.attribute("user") : null;
        String role = (session != null) ? session.attribute("role") : null;
        List<String> userFeatures = dataManager.getFeaturesForRole(role);

        if (role == null || role.isEmpty()) {
            role = "GUEST";
            userFeatures = Collections.emptyList();
            if (session != null) {
                session.attribute("role", role);
            }
        }

        model.put("user", (user != null) ? user : "guest");
        model.put("role", role);
        model.put("featuresForRole", userFeatures);
        return new ModelAndView(model, templateName);
    }

    /**
     * Formatiert eine LaTeX-Fehlermeldung für eine bessere Lesbarkeit.
     *
     * @param latexOutput Die LaTeX-Fehlermeldung, die formatiert werden soll
     * @return Die formatierte Fehlermeldung
     *
     * @author Abrorkhon Azimov
     */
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
     * @author Abrorkhon Azimov
     * @return Eine Map mit Abgeordnetendaten.
     */
    private Map<String, Object> documentToAbgeordneteMap(Document doc) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", doc.getObjectId("_id").toString());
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
        return map;
    }

    /**
     * Sucht nach Abgeordneten in der Datenbank anhand eines Suchbegriffs.
     *
     * @param searchQuery Der Suchbegriff.
     * @author Abrorkhon Azimov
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
     * Durchsucht Reden in der Datenbank anhand einer Suchanfrage.
     *
     * @param searchQuery Die Suchanfrage
     * @return Eine Liste von Maps, die die ID und den Text der gefundenen Reden enthalten
     *         oder eine leere Liste, wenn keine Reden gefunden wurden
     *
     * @author Abrorkhon Azimov
     */
    public List<Map<String, Object>> searchSpeeches(String searchQuery) {
        if (searchQuery == null || searchQuery.trim().isEmpty()) {
            return Collections.emptyList();
        }

        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("Reden");
        Bson textSearch = Filters.text("\"" + searchQuery.trim() + "\"");
        FindIterable<Document> documents = collection.find(textSearch).projection(Projections.include("ID", "Text"));
        List<Map<String, Object>> searchResults = new ArrayList<>();
        for (Document doc : documents) {
            Map<String, Object> speechMap = new HashMap<>();
            speechMap.put("ID", doc.getString("ID"));
            speechMap.put("Text", doc.getString("Text"));
            searchResults.add(speechMap);
        }
        return searchResults;
    }

    /**
     * Ruft eine Liste von Rednern aus der Datenbank ab, paginiert und begrenzt.
     *
     * @param page  Die Seitennummer der Ergebnisse (1-basiert)
     * @param limit Die maximale Anzahl von Rednern pro Seite
     * @return Eine Liste von Maps, die die Daten der Redner enthalten
     *         oder eine leere Liste, wenn keine Redner gefunden wurden
     *
     * @author Abrorkhon Azimov
     */
    public List<Map<String, Object>> getSpeakers(int page, int limit) {
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("Abgeordnete");
        FindIterable<Document> documents = collection.find().skip((page - 1) * limit).limit(limit);
        List<Map<String, Object>> speakersData = new ArrayList<>();

        for (Document doc : documents) {
            Map<String, Object> speakerMap = new HashMap<>();
            speakerMap.put("id", doc.getObjectId("_id").toString());
            speakerMap.put("ID", doc.getString("ID"));
            speakerMap.put("name", doc.getString("Name"));
            speakerMap.put("firstName", doc.getString("Vorname"));
            speakerMap.put("title", doc.getString("Anrede"));
            speakerMap.put("geburtsort", doc.getString("Geburtsort"));
            speakerMap.put("geburtsdatum", safelyFormatDate(doc, "Geburtsdatum"));
            speakerMap.put("sterbedatum", safelyFormatDate(doc, "Sterbedatum"));
            speakerMap.put("geschlecht", doc.getString("Geschlecht"));
            speakerMap.put("beruf", doc.getString("Beruf"));
            speakerMap.put("akademischertitel", doc.getString("AkadTitel"));
            speakerMap.put("religion", doc.getString("Religion"));
            speakerMap.put("vita", doc.getString("Vita"));
            speakerMap.put("partei", doc.getString("Partei"));

            List<?> fraktionenRaw = doc.getList("Fraktionen", Object.class, Collections.emptyList());
            speakerMap.put("fraktionen", fraktionenRaw.stream().map(Object::toString).collect(Collectors.toList()));

            List<?> wahlperiodenRaw = doc.getList("Wahlperioden", Object.class, Collections.emptyList());
            speakerMap.put("wahlperioden", wahlperiodenRaw.stream().map(Object::toString).collect(Collectors.toList()));

            speakersData.add(speakerMap);
        }
        return speakersData;
    }

    /**
     * Sicher formatiert ein Datum aus einem Dokument.
     *
     * @param document   Das Dokument, aus dem das Datum extrahiert werden soll
     * @param fieldName  Der Name des Feldes, das das Datum enthält
     * @return           Das formatierte Datum als Zeichenkette oder null, wenn das Datum ungültig ist
     *
     * @author Abrorkhon Azimov
     */
    private String safelyFormatDate(Document document, String fieldName) {
        Object dateObject = document.get(fieldName);
        if (dateObject instanceof Date) {
            return ((Date) dateObject).toString();
        } else {
            return (dateObject != null) ? dateObject.toString() : null;
        }
    }

    /**
     * Durchsucht die Datenbank nach einer parlamentarischen Rede anhand ihrer ID.
     *
     * Diese Methode ermöglicht es, spezifische parlamentarische Reden über ihre eindeutige ID zu finden.
     * Die Ergebnisse umfassen die Rede-ID, den Text, Sätze inklusive Sentiment-Analyse und erkannte benannte Entitäten.
     *
     * @param speechId Die ID der gesuchten Rede.
     * @return Eine Liste von Rededaten, die der gesuchten ID entsprechen. Die Liste ist leer, falls keine Rede gefunden wurde.
     * @author Kai Zhang
     */
    public List<Map<String, Object>> searchSpeechById(String speechId) {
        if (speechId == null || speechId.trim().isEmpty()) {
            return Collections.emptyList();
        }
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("nlp_abrami_data_new");

        Bson filter = Filters.eq("ID", speechId.trim());
        Bson projectionFields = Projections.fields(
                Projections.include("ID", "Text", "Sentences", "NamedEntities")
        );

        FindIterable<Document> documents = collection.find(filter).projection(projectionFields).limit(1000);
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


    /**
     * Liefert die Stammdaten der Abgeordneten basierend auf der angeforderten Seite und der Anzahl der Ergebnisse pro Seite.
     *
     * Diese Methode ermöglicht die paginierte Abfrage von Stammdaten der Abgeordneten aus der Datenbank.
     * Zu den Stammdaten gehören ID, Name, Vorname, Titel, Geburtsdatum, Geburtsort, Sterbedatum, Geschlecht, Beruf,
     * akademischer Titel, Religion, Lebenslauf (Vita), Parteizugehörigkeit, Fraktionen und Wahlperioden.
     *
     * @param page Die Seitenzahl der Abfrage.
     * @param limit Die Anzahl der Ergebnisse pro Seite.
     * @return Eine Liste von Stammdaten der Abgeordneten.
     * @author Kai Zhang
     */
    @Override
    public List<Map<String, Object>> getStammdaten(int page, int limit) {
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("Abgeordnete");

        int skipAmount = (page - 1) * limit + 1;

        FindIterable<Document> documents = collection.find().skip(skipAmount).limit(limit);
        List<Map<String, Object>> abgeordneteData = new ArrayList<>();

        for (Document doc : documents) {
            Map<String, Object> abgeordneteMap = new HashMap<>();
            abgeordneteMap.put("id", doc.getObjectId("_id").toString());
            abgeordneteMap.put("ID", doc.getString("ID"));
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

            List<?> fraktionenRaw = doc.getList("Fraktionen", Object.class, Collections.emptyList());
            List<Map<String, Object>> fraktionenList = new ArrayList<>();
            for (Object fraktionObj : fraktionenRaw) {
                if (fraktionObj instanceof Document) {
                    Document fraktionDoc = (Document) fraktionObj;
                    Map<String, Object> fraktionMap = new HashMap<>();
                    fraktionMap.put("name", fraktionDoc.getString("name"));
                    fraktionenList.add(fraktionMap);
                }
            }
            abgeordneteMap.put("fraktionen", fraktionenList);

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
                    wahlperiodenList.add(wpMap);
                }
            }
            abgeordneteMap.put("wahlperioden", wahlperiodenList);

            List<Document> bilderList = doc.getList("Bilder", Document.class, Collections.emptyList());
            if (!bilderList.isEmpty()) {

                Document primaryImage = bilderList.get(0);
                String imageUrl = primaryImage.getString("url");
                abgeordneteMap.put("imageUrl", imageUrl);
            }

            abgeordneteData.add(abgeordneteMap);
        }
        return abgeordneteData;
    }

    /**
     * Liefert eine Liste aller Reden aus der Datenbank ohne spezifische Filterung.
     *
     * Diese Methode ermöglicht es, alle in der Datenbank gespeicherten Reden abzurufen. Die zurückgegebenen Reden
     * enthalten Informationen wie die Rede-ID, den Text der Rede, die Sätze mit Sentiment-Analyse und benannte Entitäten.
     *
     * @return Eine Liste von Rededaten. Jedes Element der Liste ist eine Map, die die Daten einer Rede enthält.
     * @author Kai Zhang
     */
    @Override
    public List<Map<String, Object>> getReden() {
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("nlp_abrami_data_new");

        Bson projectionFields = Projections.fields(
                Projections.include("ID", "Text", "Sentences", "NamedEntities")
        );

        FindIterable<Document> documents = collection.find().projection(projectionFields).limit(1000);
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

    /**
     * Ermittelt die Anzahl der Reden pro Sprecher und lädt das zugehörige Bild des Sprechers.
     *
     * Diese Methode aggregiert Daten aus der Sammlung der Reden und verknüpft sie mit Bildern der Sprecher
     * aus der Sammlung der Abgeordneten, basierend auf deren ID. Das Ergebnis ist eine Map, die jedem Sprecher
     * (über ihre ID) ein weiteres Map-Objekt zuordnet, das die Anzahl der Reden und den Bild-URL enthält.
     *
     * @return Eine Map, die jedem Sprecher die Anzahl der Reden und den Bild-URL zuordnet.
     * @author Kai Zhang
     */
    public Map<String, Map<String, Object>> fetchSpeechCountBySpeakerAndImage() {
        MongoCollection<Document> redenCollection = dataManager.getDatabase().getCollection("Reden");
        MongoCollection<Document> abgeordneteCollection = dataManager.getDatabase().getCollection("Abgeordnete");

        AggregateIterable<Document> aggregatedReden = redenCollection.aggregate(Arrays.asList(
                Aggregates.group("$RednerID", Accumulators.sum("count", 1))
        ));

        Map<String, Map<String, Object>> speechCountAndImageMap = new HashMap<>();

        aggregatedReden.forEach((Consumer<? super Document>) doc -> {
            String rednerId = doc.getString("_id");

            Number count = (Number) doc.get("count");
            long countValue = count.longValue();

            Document abgeordneteDoc = abgeordneteCollection.find(Filters.eq("ID", rednerId)).first();

            String imageUrl = null;

            if (abgeordneteDoc != null) {
                List<Document> bilderList = abgeordneteDoc.getList("Bilder", Document.class, Collections.emptyList());
                if (!bilderList.isEmpty()) {
                    Document primaryImage = bilderList.get(0);
                    imageUrl = primaryImage.getString("url");
                }
            }

            Map<String, Object> details = new HashMap<>();
            details.put("count", countValue);
            details.put("imageUrl", imageUrl);
            speechCountAndImageMap.put(rednerId, details);
        });

        return speechCountAndImageMap;
    }

    /**
     * Ruft benannte Entitäten aus Reden innerhalb eines spezifizierten Datumsbereichs ab.
     *
     * Diese Methode ist darauf ausgerichtet, benannte Entitäten (z. B. Personen, Orte, Organisationen) aus parlamentarischen
     * Reden zu extrahieren und zu analysieren. Sie ermöglicht es, den Fokus von Diskussionen zu verstehen und Schlüsselthemen
     * zu identifizieren, die über ausgewählte Zeiträume hinweg erwähnt werden.
     *
     * @param startDate Das Startdatum des Zeitraums im Format YYYY-MM-DD. Wenn null oder leer, wird der Filter nicht angewendet.
     * @param endDate Das Enddatum des Zeitraums im Format YYYY-MM-DD. Wenn null oder leer, wird der Filter nicht angewendet.
     * @return Eine Liste von Maps, jede Map repräsentiert eine Rede, identifiziert durch ihre ID, inklusive einer Liste von erkannten
     * benannten Entitäten innerhalb der Rede.
     * @author Kai Zhang
     */
    public List<Map<String, Object>> fetchNamedEntitiesFromDB(@Nullable String startDate, @Nullable String endDate) {
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("RedenIncudingNLPAbramiDataNew");

        List<Bson> filters = new ArrayList<>();
        filters.add(Filters.exists("NamedEntities", true));

        if (startDate != null && !startDate.isEmpty() && endDate != null && !endDate.isEmpty()) {
            // Date filter construction
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate startLocalDate = LocalDate.parse(startDate, formatter);
            LocalDate endLocalDate = LocalDate.parse(endDate, formatter);
            Date start = Date.from(startLocalDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
            Date end = Date.from(endLocalDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

            filters.add(Filters.and(Filters.gte("Datum", start), Filters.lt("Datum", end)));
        }

        Bson dateFilter = filters.size() > 1 ? Filters.and(filters) : filters.get(0);

        Bson projectionFields = Projections.fields(Projections.include("ID", "NamedEntities"));
        FindIterable<Document> documents = collection.find(dateFilter).projection(projectionFields);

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

    /**
     * Ruft Ergebnisse der Sentiment-Analyse für Sätze innerhalb von Reden in einem spezifizierten Datumsbereich ab.
     *
     * Diese Methode ist entscheidend für die Sentiment-Analyse und bietet Einblicke in den emotionalen Ton parlamentarischer Reden.
     * Durch das Abrufen von Sentiment-Werten für Sätze unterstützt sie die Bewertung der allgemeinen Sentiment-Tendenz über
     * verschiedene Zeitperioden hinweg.
     *
     * @param startDate Das Startdatum des Zeitraums im Format YYYY-MM-DD. Wenn null oder leer, wird der Filter nicht angewendet.
     * @param endDate Das Enddatum des Zeitraums im Format YYYY-MM-DD. Wenn null oder leer, wird der Filter nicht angewendet.
     * @return Eine Liste von Maps, jede repräsentiert eine Rede mit ihrer ID und einer Liste von Sätzen mit zugeordneten Sentiment-Werten.
     * @author Kai Zhang
     */
    public List<Map<String, Object>> fetchSentimentsFromDB(@Nullable String startDate, @Nullable String endDate) {
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("RedenIncudingNLPAbramiDataNew");

        List<Bson> filters = new ArrayList<>();
        filters.add(Filters.elemMatch("Sentences", Filters.exists("Sentiment", true)));

        if (startDate != null && !startDate.isEmpty() && endDate != null && !endDate.isEmpty()) {
            // Date filter construction
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate startLocalDate = LocalDate.parse(startDate, formatter);
            LocalDate endLocalDate = LocalDate.parse(endDate, formatter);
            Date start = Date.from(startLocalDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
            Date end = Date.from(endLocalDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

            filters.add(Filters.and(Filters.gte("Datum", start), Filters.lt("Datum", end)));
        }

        Bson filter = filters.size() > 1 ? Filters.and(filters) : filters.get(0);

        Bson projectionFields = Projections.fields(Projections.include("ID", "Sentences.Sentiment"));
        FindIterable<Document> documents = collection.find(filter).projection(projectionFields);

        List<Map<String, Object>> sentimentsData = new ArrayList<>();

        for (Document doc : documents) {
            String id = doc.getString("ID");
            List<Document> sentences = doc.getList("Sentences", Document.class);

            List<Map<String, Object>> sentencesWithSentiment = new ArrayList<>();
            for (Document sentenceDoc : sentences) {
                Map<String, Object> sentenceMap = new HashMap<>();
                String sentiment = sentenceDoc.getString("Sentiment");
                if (sentiment != null) { // Avoid NPE
                    sentenceMap.put("Sentence", sentenceDoc.getString("Sentence"));
                    sentenceMap.put("Sentiment", sentiment);
                    sentencesWithSentiment.add(sentenceMap);
                }
            }

            Map<String, Object> sentimentDataMap = new HashMap<>();
            sentimentDataMap.put("ID", id);
            sentimentDataMap.put("Sentences", sentencesWithSentiment);

            sentimentsData.add(sentimentDataMap);
        }
        return sentimentsData;
    }

    /**
     * Ermittelt die Anzahl der Reden innerhalb eines bestimmten Datumsbereichs.
     *
     * Diese Methode ist nützlich, um Trends oder Muster in der Häufigkeit parlamentarischer Reden über die Zeit zu identifizieren.
     *
     * @param startDate Das Startdatum des Zeitbereichs im Format YYYY-MM-DD.
     * @param endDate Das Enddatum des Zeitbereichs im Format YYYY-MM-DD.
     * @return Eine Map, die jedem Sprecher die Anzahl der Reden im angegebenen Zeitraum zuordnet.
     * @author Kai Zhang
     */
    public Map<String, Long> fetchSpeechCountByDate(String startDate, String endDate) {
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("Reden");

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

    /**
     * Ruft Daten zu Wortarten (Parts of Speech, POS) für Reden innerhalb eines spezifizierten Datumsbereichs ab.
     *
     * Diese Methode ist wesentlich für die Analyse linguistischer Muster in parlamentarischen Reden, indem sie die Verteilung
     * der Wortarten identifiziert. Sie aggregiert die Anzahl jedes POS-Tags, der innerhalb des spezifizierten Datumsbereichs
     * vorkommt.
     *
     * @param startDate Das Startdatum des Zeitraums im Format YYYY-MM-DD. Wenn null oder leer, wird der Filter nicht angewendet.
     * @param endDate Das Enddatum des Zeitraums im Format YYYY-MM-DD. Wenn null oder leer, wird der Filter nicht angewendet.
     * @return Eine Liste von Dokumenten, jedes repräsentiert einen POS-Tag mit seiner aggregierten Anzahl.
     * @author Kai Zhang
     */
    public List<Document> fetchPOSData(@Nullable String startDate, @Nullable String endDate) {
        MongoCollection<Document> POSCollection = dataManager.getDatabase().getCollection("RedenIncudingNLPAbramiDataNew");

        List<Bson> filters = new ArrayList<>();
        filters.add(Filters.exists("POSData", true));

        if (startDate != null && !startDate.isEmpty() && endDate != null && !endDate.isEmpty()) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate startLocalDate = LocalDate.parse(startDate, formatter);
            LocalDate endLocalDate = LocalDate.parse(endDate, formatter);
            Date start = Date.from(startLocalDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
            Date end = Date.from(endLocalDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

            filters.add(Filters.and(Filters.gte("Datum", start), Filters.lt("Datum", end)));
        }

        Bson dateFilter = filters.size() > 1 ? Filters.and(filters) : filters.get(0);

        List<Bson> pipeline = Arrays.asList(
                Aggregates.match(dateFilter),
                Aggregates.unwind("$POSData"),
                Aggregates.group("$POSData.POS", Accumulators.sum("count", 1)),
                Aggregates.sort(Sorts.ascending("_id"))
        );

        AggregateIterable<Document> posCounts = POSCollection.aggregate(pipeline);
        List<Document> result = new ArrayList<>();
        posCounts.into(result);
        return result;
    }

    /**
     * Ruft Kategoriedaten für die Erstellung einer Sunburst-Visualisierung ab, basierend auf der kategorisierten Analyse
     * von Reden innerhalb eines spezifizierten Datumsbereichs.
     *
     * Diese Methode verarbeitet und organisiert Redendaten in hierarchische Kategorien, die für Sunburst-Visualisierungen
     * geeignet sind. Sie ist ausschlaggebend für die Visualisierung der Verteilung von Redeinhalten über die Zeit, wobei
     * vorherrschende Themen und Diskussionsthemen hervorgehoben werden.
     *
     * @param startDate Das Startdatum des Zeitraums im Format YYYY-MM-DD. Wenn null, wird der Filter nicht angewendet.
     * @param endDate Das Enddatum des Zeitraums im Format YYYY-MM-DD. Wenn null, wird der Filter nicht angewendet.
     * @return Ein JSON-String, der die hierarchische Struktur der Kategorien und ihre zugehörigen Wörter darstellt, zusammen
     * mit den Punktzahlen, die die Relevanz jeder Kategorie oder jedes Wortes angeben.
     * @author Kai Zhang
     */
    public String fetchCategoryDataForSunburst(@Nullable String startDate, @Nullable String endDate) {
        MongoCollection<Document> collection = dataManager.getDatabase().getCollection("RedenIncudingNLPAbramiDataNew");

        List<Bson> filters = new ArrayList<>();

        filters.add(Filters.exists("CategoryCoveredData", true));
        filters.add(Filters.ne("CategoryCoveredData", Collections.emptyList()));

        if (startDate != null && endDate != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate startLocalDate = LocalDate.parse(startDate, formatter);
            LocalDate endLocalDate = LocalDate.parse(endDate, formatter).plusDays(1);

            Date start = Date.from(startLocalDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
            Date end = Date.from(endLocalDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

            filters.add(Filters.gte("Datum", start));
            filters.add(Filters.lt("Datum", end));
        }

        Bson combinedFilter = Filters.and(filters);

        FindIterable<Document> documents = collection.find(combinedFilter).limit(2);

        Map<String, Object> root = new HashMap<>();
        root.put("name", "Root");
        List<Map<String, Object>> categoriesList = new ArrayList<>();

        for (Document doc : documents) {
            List<Document> categoryCoveredData = doc.getList("CategoryCoveredData", Document.class);
            for (Document categoryData : categoryCoveredData) {
                String category = categoryData.getString("Category");

                String[] parts = category.split(" \\(Score: ");
                String categoryName = parts[0];
                double score = parts.length > 1 ? Double.parseDouble(parts[1].replace(")", "")) : 0;
                String word = categoryData.getString("Word");

                Map<String, Object> categoryNode = categoriesList.stream()
                        .filter(m -> categoryName.equals(m.get("name")))
                        .findFirst()
                        .orElseGet(() -> {
                            Map<String, Object> newCategoryNode = new HashMap<>();
                            newCategoryNode.put("name", categoryName);
                            newCategoryNode.put("children", new ArrayList<>());
                            categoriesList.add(newCategoryNode);
                            return newCategoryNode;
                        });

                List<Map<String, Object>> children = (List<Map<String, Object>>) categoryNode.get("children");
                Map<String, Object> wordNode = new HashMap<>();
                wordNode.put("name", word);
                wordNode.put("size", score);
                children.add(wordNode);
            }
        }

        root.put("children", categoriesList);

        Gson gson = new Gson();
        return gson.toJson(root);
    }


    /**
     * Gibt eine Liste von Natural Language Processing (NLP)-Daten zurück.
     *
     * @return Eine Liste von Maps, die die NLP-Daten enthalten, oder null, wenn keine Daten verfügbar sind
     *
     * @author Kai Zhang
     */
    @Override
    public List<Map<String, Object>> getNLP() {
        return null;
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
     * @author Noah Stein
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
     * @author Noah Stein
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

    /**
     * Methode um den Sätzen aus der Parsed Rede Map die entsprechenden Sentimentwerte anhand der Sentences aus der NLP
     * Collection zuzuordnen
     * @param parsedRede Die Geparsde Rede unterteilt in Rede und Kommentare
     * @param nlpSentences Die Sentences aus der NLP Collection
     * @return Die Liste der geparsden Rede mit Sentimentwerten für die Sätze
     * @author Noah Stein
     */
    private List<Map<String, Object>> addSentimentToRede(List<Map<String, String>> parsedRede, List<Map<String, Object>> nlpSentences) {
        List<Map<String, Object>> redeWithSentiments = new ArrayList<>();

        for (Map<String, String> segment : parsedRede) {
            if (segment.containsKey("Redetext")) {
                String redetext = segment.get("Redetext");
                String[] senteces = redetext.split("(?<=[.!?])\\s+");

                for (String sentence : senteces) {
                    Map<String, Object> enrichedSentence = new HashMap<>();
                    enrichedSentence.put("Sentence", sentence.trim());
                    Map<String, Object> matchingNlpSentence = matchNLPSentence(sentence.trim(), nlpSentences);
                    if (matchingNlpSentence != null) {
                        enrichedSentence.putAll(matchingNlpSentence);
                    } else {
                        enrichedSentence.put("Sentiment", "No sentiment found");
                    }
                    redeWithSentiments.add(enrichedSentence);
                }
            } else if (segment.containsKey("Kommentar")) {
                Map<String, Object> commentEntry = new HashMap<>();
                commentEntry.put("Kommentar", segment.get("Kommentar"));
                redeWithSentiments.add(commentEntry);
            }
        }
        return redeWithSentiments;
    }
}
