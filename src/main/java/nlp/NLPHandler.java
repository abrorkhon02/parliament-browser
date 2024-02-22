package nlp;

import implementations.RedeImpl;
import interfaces.NLPHandlerInterface;
import org.apache.uima.jcas.JCas;
import org.bson.Document;

import java.util.Map;

public class NLPHandler implements NLPHandlerInterface {

    @Override
    public void setupDUUIPipeline() throws Exception {

    }

    @Override
    public void runDUUIPipeline(JCas jCas) throws Exception {

    }

    @Override
    public void analyseReden(Map<Object, RedeImpl> redenMap) throws Exception {

    }

    @Override
    public Document getResult(JCas jCas, Object redeID) throws Exception {
        return null;
    }

    @Override
    public void serializeNLPData(Document nlpData, String filePath) throws Exception {

    }

    @Override
    public Document deserializeNLPData(String filePath) throws Exception, ClassNotFoundException {
        return null;
    }
}
