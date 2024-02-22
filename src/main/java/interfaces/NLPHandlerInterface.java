package interfaces;

import implementations.RedeImpl;
import org.apache.uima.jcas.JCas;
import org.bson.Document;

import java.util.Map;

public interface NLPHandlerInterface {

    /**
     * Initialisiert und konfiguriert die Pipeline für die Verarbeitung.
     *
     * @throws Exception bei Fehlern während der Setup-Phase.
     */
    void setupDUUIPipeline() throws Exception;

    /**
     * Verarbeitet die gegebenen jCas Objekte mit der zuvor eingerichteten Pipeline.
     *
     * @param jCas Das jCas Objekt, das die Rede enthält, die analysiert werden soll.
     * @throws Exception bei Fehlern während der Verarbeitung.
     */
    void runDUUIPipeline(JCas jCas) throws Exception;

    /**
     * Analysiert die gegebenen Reden mit NLP-Tools wie spaCy und GerVader.
     *
     * @param redenMap Eine Map, die die DB ID als Schlüssel und das Redeobjekt als Wert enthält.
     * @throws Exception bei Fehlern während der Analyse.
     */
    void analyseReden(Map<Object, RedeImpl> redenMap) throws Exception;

    /**
     * Extrahiert die für die Aufgabe erforderlichen Werte aus den Ergebnissen der Pipeline.
     *
     * @param jCas Das jCas Objekt, das die analysierte Rede enthält.
     * @param redeID Die Datenbank-ID der Rede.
     * @return Ein Document, das die NLP-Daten enthält.
     * @throws Exception bei Fehlern während der Extraktion der Daten.
     */
    Document getResult(JCas jCas, Object redeID) throws Exception;

    /**
     * Serialisiert die Analyseergebnisse für die spätere Verwendung oder Speicherung.
     *
     * @param nlpData Das Document, das die NLP-Analyseergebnisse enthält.
     * @param filePath Der Pfad, unter dem die serialisierten Daten gespeichert werden sollen.
     * @throws Exception bei Fehlern während des Serialisierungsvorgangs.
     */
    void serializeNLPData(Document nlpData, String filePath) throws Exception;

    /**
     * Deserialisiert die NLP-Analyseergebnisse von einer Datei.
     *
     * @param filePath Der Pfad zur Datei, die die serialisierten NLP-Daten enthält.
     * @return Ein Document, das die deserialisierten NLP-Analyseergebnisse enthält.
     * @throws Exception bei Fehlern während des Deserialisierungsvorgangs.
     * @throws ClassNotFoundException wenn die Klasse des serialisierten Objekts nicht gefunden wird.
     */
    Document deserializeNLPData(String filePath) throws Exception, ClassNotFoundException;
}
