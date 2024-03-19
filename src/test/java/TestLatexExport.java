import freemarker.template.TemplateException;
import latex.LatexExporter;


import java.io.*;


public class TestLatexExport {

    public static void main(String[] args) throws IOException, TemplateException {
        //Note: output can be found at src/main/resources/templates/output
        LatexExporter myLatex = new LatexExporter();
        myLatex.toTextOneSitzzung(20, 154);
    }
}
