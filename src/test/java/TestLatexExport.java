import freemarker.template.TemplateException;
import latex.LatexExporter;
import java.io.*;


public class TestLatexExport {
    public static void main(String[] args) throws IOException, TemplateException {
        //Note: output can be found at src/main/resources/templates/output
        // Pictures in same folder as file while compiling !!!!!!!!!!!! - requirement
        LatexExporter myLatex = new LatexExporter();
//        myLatex.toTextOneSitzung(20, 152);
//        myLatex.toTextThreeSitzungen(20,152);
//        myLatex.toTexAllSitzungen();
    }
}
