package data.api;

import data.impl.RedeImpl;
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
     * Serialisiert die Analyseergebnisse für die spätere Verwendung oder Speicherung.
     *
     * @param jCas jcas was serialisiert werden soll
     * @throws Exception bei Fehlern während des Serialisierungsvorgangs.
     */
    String serializeNLPData(JCas jCas) throws Exception;

    /**
     * Deserialisiert die NLP-Analyseergebnisse von einer Datei.
     *
     * @param serializedResult Das serialisierte JCas objekt
     * @return Ein Document, das die deserialisierten NLP-Analyseergebnisse enthält.
     * @throws Exception bei Fehlern während des Deserialisierungsvorgangs.
     * @throws ClassNotFoundException wenn die Klasse des serialisierten Objekts nicht gefunden wird.
     */
    JCas deserializeNLPData(String serializedResult) throws Exception, ClassNotFoundException;
}
