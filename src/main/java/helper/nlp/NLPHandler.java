package helper.nlp;

import com.mongodb.client.MongoCollection;
import data.impl.KommentarImpl;
import data.impl.RedeImpl;
import data.api.NLPHandlerInterface;
import database.MongoDBDataManager;
import de.tudarmstadt.ukp.dkpro.core.api.lexmorph.type.pos.POS;
import de.tudarmstadt.ukp.dkpro.core.api.ner.type.NamedEntity;
import de.tudarmstadt.ukp.dkpro.core.api.segmentation.type.Sentence;
import de.tudarmstadt.ukp.dkpro.core.api.segmentation.type.Token;
import de.tudarmstadt.ukp.dkpro.core.api.syntax.type.dependency.Dependency;
import org.apache.uima.UIMAException;
import org.apache.uima.cas.impl.XCASDeserializer;
import org.apache.uima.cas.impl.XmiCasSerializer;
import org.apache.uima.fit.factory.JCasFactory;
import org.apache.uima.fit.util.JCasUtil;
import org.apache.uima.jcas.JCas;
import org.bson.Document;
import org.hucompute.textimager.uima.type.GerVaderSentiment;
import org.hucompute.textimager.uima.type.category.CategoryCoveredTagged;
import org.texttechnologylab.DockerUnifiedUIMAInterface.DUUIComposer;
import org.texttechnologylab.DockerUnifiedUIMAInterface.driver.DUUIRemoteDriver;
import org.texttechnologylab.DockerUnifiedUIMAInterface.lua.DUUILuaContext;
import org.apache.uima.jcas.tcas.Annotation;
import org.xml.sax.SAXException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * NLP Handler für das Processing der Reden. Wie haben trotzdem die von Abrami bereitgestellten Daten benutzt, da die
 * Remote Server nicht richtig liefen
 * @author Noah Stein
 * @author Abrorkhon Azimov
 */
public class NLPHandler implements NLPHandlerInterface {

    private MongoDBDataManager dataManager;
    private DUUIComposer composer;
    private volatile double currentProgressPercentage = 0.0;
    private volatile boolean stopRequested = false;
    private final double progressIncrement;
    private volatile int totalSteps = 5;
    private Thread nlpThread;
    private String currentSpeechId;

    /**
     * Konstruktor für den NLPHelper.
     *
     * @param outDataManager Ein MongoDBDataManager-Objekt für die Datenbankverbindung.
     * @throws Exception Wenn ein Fehler beim Einrichten der NLP-Pipeline auftritt.
     */
    public NLPHandler(MongoDBDataManager outDataManager) throws Exception {
        this.dataManager = outDataManager;
        this.progressIncrement = 100.0 / totalSteps;
        setupDUUIPipeline();
    }

    /**
     * Konfiguriert die NLP-Pipeline für die Verarbeitung von Textdaten.
     *
     * @throws Exception Wenn ein Fehler beim Einrichten der NLP-Pipeline auftritt.
     */
    @Override
    public void setupDUUIPipeline() throws Exception {
        DUUILuaContext ctx = new DUUILuaContext().withJsonLibrary();
        composer = new DUUIComposer()
                .withSkipVerification(true)
                .withLuaContext(ctx);

        DUUIRemoteDriver remoteDriver = new DUUIRemoteDriver();
        composer.addDriver(remoteDriver);

        int iWorkers = 2;

        composer.add(new DUUIRemoteDriver.Component("http://spacy.lehre.texttechnologylab.org").withScale(iWorkers));
        composer.add(new DUUIRemoteDriver.Component("http://gervader.lehre.texttechnologylab.org").withScale(iWorkers)
                .withParameter("selection", "text,de.tudarmstadt.ukp.dkpro.core.api.segmentation.type.Sentence"));
        composer.add(new DUUIRemoteDriver.Component("http://parlbert.lehre.texttechnologylab.org").withScale(iWorkers));
    }

    /**
     * Setzt den Fortschritt der Verarbeitung zurück.
     */
    public void resetProgress() {
        currentProgressPercentage = 0.0;
        stopRequested = false;
    }

    /**
     * Fordert das Stoppen der NLP-Verarbeitung an.
     */
    public void requestStop() {
        stopRequested = true;
        if (nlpThread != null && nlpThread.isAlive()) {
            nlpThread.interrupt();
        }
    }

    /**
     * Gibt den aktuellen Status der Verarbeitung zurück.
     *
     * @return Eine Map mit Informationen über den aktuellen Verarbeitungsstatus.
     */
    public Map<String, Object> getProcessingStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("currentSpeechId", currentSpeechId);
        status.put("progress", currentProgressPercentage);
        status.put("stopped", stopRequested);
        return status;
    }

    /**
     * Erhöht den Fortschritt der Verarbeitung um den entsprechenden Prozentsatz.
     */
    public void incrementProcessingPercentage() {
        currentProgressPercentage += progressIncrement;
        if (currentProgressPercentage > 100.0) {
            currentProgressPercentage = 100.0;
        }
    }

    /**
     * Verarbeitet alle Kommentare in der Datenbank bis zu einer bestimmten Anzahl.
     *
     * @param limit Die maximale Anzahl der zu verarbeitenden Kommentare.
     * @throws Exception Wenn ein Fehler bei der Verarbeitung auftritt.
     */
    public void processAllComments(int limit) throws Exception {
        List<KommentarImpl> comments = dataManager.fetchSomeComments(limit);

        for (KommentarImpl comment : comments) {
            JCas jCas = processCommentNLP(comment);
            Document nlpResults = extractNLPResults(jCas);
            displayNLPResults(nlpResults);
            updateMongoDBWithNLPResults(nlpResults, comment.getId(), dataManager);
        }
    }

    /**
     * Verarbeitet alle Reden in der Datenbank bis zu einer bestimmten Anzahl.
     *
     * @param limit Die maximale Anzahl der zu verarbeitenden Reden.
     * @throws Exception Wenn ein Fehler bei der Verarbeitung auftritt.
     */
    public void processAllSpeeches(int limit) throws Exception {
        resetProgress();
        List<RedeImpl> speeches = dataManager.fetchSomeSpeeches(limit);

        for (RedeImpl speech : speeches) {
            JCas jCas = processSpeechNLP(speech);
            Document nlpResults = extractNLPResults(jCas);
            displayNLPResults(nlpResults);
            updateMongoDBWithNLPResults(nlpResults, speech.getId(), dataManager);
        }
    }

    /**
     * Verarbeitet einen gegebenen Text mit der NLP-Pipeline und gibt das JCas-Objekt zurück.
     *
     * @param text Der zu verarbeitende Text.
     * @return Das JCas-Objekt nach der Verarbeitung.
     * @throws Exception Wenn ein Fehler bei der Verarbeitung auftritt.
     */
    public JCas processNLP(String text) throws Exception {
        JCas jCas = JCasFactory.createText(text, "de");
        composer.run(jCas);
        return jCas;
    }

    /**
     * Verarbeitet einen Kommentar mit der NLP-Pipeline und gibt das JCas-Objekt zurück.
     *
     * @param comment Der zu verarbeitende Kommentar.
     * @return Das JCas-Objekt nach der Verarbeitung des Kommentars.
     * @throws Exception Wenn ein Fehler bei der Verarbeitung auftritt.
     */
    public JCas processCommentNLP(KommentarImpl comment) throws Exception {
        return processNLP(comment.getText());
    }

    /**
     * Verarbeitet eine Rede mit der NLP-Pipeline und gibt das JCas-Objekt zurück.
     *
     * @param speech Die zu verarbeitende Rede.
     * @return Das JCas-Objekt nach der Verarbeitung der Rede.
     * @throws Exception Wenn ein Fehler bei der Verarbeitung auftritt.
     */
    public JCas processSpeechNLP(RedeImpl speech) throws Exception {
        return processNLP(speech.getText());
    }

    /**
     * Extrahiert NLP-Ergebnisse aus einem JCas-Objekt und gibt sie als MongoDB-Dokument zurück.
     *
     * @param jCas Das JCas-Objekt mit den NLP-Ergebnissen.
     * @return Ein MongoDB-Dokument mit den extrahierten NLP-Ergebnissen.
     * @throws IOException Wenn ein Fehler beim Serialisieren auftritt.
     * @throws SAXException Wenn ein Fehler beim Deserialisieren auftritt.
     * @throws UIMAException Wenn ein Fehler bei der Verarbeitung auftritt.
     */
    public Document extractNLPResults(JCas jCas) throws Exception {
        Document nlpResults = new Document();

        // Extrahieren aller Annotationen
        List<Annotation> allAnnotations = new ArrayList<>(JCasUtil.select(jCas, Annotation.class));
        List<Document> allAnnotationsDocuments = convertAnnotationsToDocs(allAnnotations);
        nlpResults.append("Sentiment and POS Data", allAnnotationsDocuments);

        // Named Entities
        List<Document> namedEntities = JCasUtil.select(jCas, NamedEntity.class).stream()
                .map(ne -> new Document("text", ne.getCoveredText()).append("type", ne.getValue()))
                .collect(Collectors.toList());
        nlpResults.append("namedEntities", namedEntities);

        // Tokens
        List<Document> tokens = JCasUtil.select(jCas, Token.class).stream()
                .map(token -> new Document("token", token.getCoveredText()))
                .collect(Collectors.toList());
        nlpResults.append("tokens", tokens);

        // Sentences
        List<Document> sentences = JCasUtil.select(jCas, Sentence.class).stream()
                .map(sentence -> new Document("sentence", sentence.getCoveredText()))
                .collect(Collectors.toList());
        nlpResults.append("sentences", sentences);

        // Dependencies
        List<Document> dependencies = JCasUtil.select(jCas, Dependency.class).stream()
                .map(dep -> new Document("dependency", dep.getDependencyType())
                        .append("governor", dep.getGovernor().getCoveredText())
                        .append("dependent", dep.getDependent().getCoveredText()))
                .collect(Collectors.toList());
        nlpResults.append("dependencies", dependencies);

        //Topics
        List<Document> topics = JCasUtil.select(jCas, CategoryCoveredTagged.class).stream()
                .map(topic -> new Document("value", topic.getValue())
                        .append("score", topic.getScore())
                        .append("tags", topic.getTags()))
                .collect(Collectors.toList());
        nlpResults.append("topics", topics);

        String serializedJCas = serializeNLPData(jCas);
//        JCas deserializedJCas = deserializeNLPResults(serializedJCas);
//        System.out.println(deserializedJCas);
        nlpResults.append("serializedJCas", serializedJCas);
//        nlpResults.append("DeserializedJCas", deserializedJCas);
        return nlpResults;
    }

    /**
     * Konvertiert eine Liste von Annotationen in MongoDB-Dokumente.
     *
     * @param annotations Die Liste von Annotationen.
     * @return Eine Liste von MongoDB-Dokumenten, die die Annotationen repräsentieren.
     */
    public static List<Document> convertAnnotationsToDocs(List<Annotation> annotations) {
        List<Document> documentsList = new ArrayList<>();

        for (Annotation annotation : annotations) {
            Document annotationDoc = new Document();
            annotationDoc.put("begin", annotation.getBegin());
            annotationDoc.put("end", annotation.getEnd());

            if (annotation instanceof POS) {
                POS posAnnotation = (POS) annotation;
                annotationDoc.put("value", posAnnotation.getPosValue());
                annotationDoc.put("type", annotation.getType().getShortName());
            } else if (annotation instanceof GerVaderSentiment) {
                GerVaderSentiment sentiment = (GerVaderSentiment) annotation;
                annotationDoc.put("value", sentiment.getSentiment());
                annotationDoc.put("subjectivity", sentiment.getSubjectivity());
                annotationDoc.put("positive", sentiment.getPos());
                annotationDoc.put("negative", sentiment.getNeg());
                annotationDoc.put("neutral", sentiment.getNeu());
            } else {
                annotationDoc.put("value", annotation.getCoveredText());
            }
            documentsList.add(annotationDoc);
        }

        return documentsList;
    }

    @Override
    public String serializeNLPData(JCas jCas) throws Exception {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        XmiCasSerializer.serialize(jCas.getCas(), outputStream);
        return outputStream.toString();
    }

    @Override
    public JCas deserializeNLPData(String serializedResult) throws Exception, ClassNotFoundException {
        JCas jcas = JCasFactory.createJCas();
        ByteArrayInputStream inputStream = new ByteArrayInputStream(serializedResult.getBytes());
        XCASDeserializer.deserialize(inputStream, jcas.getCas());
        return jcas;
    }

    /**
     * Zeigt die NLP-Ergebnisse in der Konsole an.
     *
     * @param nlpResults Das MongoDB-Dokument mit den NLP-Ergebnissen.
     */
    private static void displayNLPResults(Document nlpResults) {
        System.out.println("NLP Results:");
        System.out.println(nlpResults.toJson());
    }

    /**
     * Aktualisiert die MongoDB-Datenbank mit den NLP-Ergebnissen für ein bestimmtes Dokument.
     *
     * @param nlpResults     Das MongoDB-Dokument mit den NLP-Ergebnissen.
     * @param documentId     Die eindeutige Kennung des zu aktualisierenden Dokuments.
     * @param inDataManager  Ein MongoDBDataManager-Objekt für die Datenbankverbindung.
     */
    private static void updateMongoDBWithNLPResults(Document nlpResults, String documentId, MongoDBDataManager inDataManager) {
        String inCollectionName = "NLPResults";
        MongoCollection<Document> collection = inDataManager.getDatabase().getCollection(inCollectionName);

        Document query = new Document("_id", documentId);
        Document update = new Document("$set", new Document("nlpResults", nlpResults));

        if (collection.countDocuments(query) == 0) {
            Document newDocument = new Document("_id", documentId).append("nlpResults", nlpResults);
            collection.insertOne(newDocument);
        } else {
            collection.updateOne(query, update);
        }
    }
}
