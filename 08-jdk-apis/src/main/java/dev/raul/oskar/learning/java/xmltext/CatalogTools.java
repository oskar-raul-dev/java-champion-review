package dev.raul.oskar.learning.java.xmltext;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.xml.transform.Templates;
import javax.xml.transform.TransformerException;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.Validator;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import org.w3c.dom.Document;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

/** Validar con XSD, consultar con XPath y transformar con XSLT. */
public final class CatalogTools {

    // Schema y Templates son inmutables y se comparten; Validator, Transformer y XPath, no
    private static final Schema SCHEMA = loadSchema();
    private static final Templates TO_HTML = loadTemplates();

    private CatalogTools() {
    }

    /** Todos los problemas con su línea; vacío si el documento cumple el esquema. */
    public static List<String> validate(String xml) throws IOException, SAXException {
        List<String> problems = new ArrayList<>();
        Validator validator = SCHEMA.newValidator();
        validator.setErrorHandler(new ErrorHandler() { // sin handler, se detiene en el primer error
            @Override
            public void warning(SAXParseException e) {
                error(e);
            }

            @Override
            public void error(SAXParseException e) {
                problems.add("línea " + e.getLineNumber() + ": " + e.getMessage());
            }

            @Override
            public void fatalError(SAXParseException e) throws SAXException {
                throw e; // el XML está mal formado: no hay cómo seguir
            }
        });
        validator.validate(new StreamSource(new StringReader(xml)));
        return problems;
    }

    /** El nombre de un producto. El SKU va como variable: pegarlo en la expresión permitiría inyectar XPath. */
    public static String nameOf(Document catalog, String sku) throws XPathExpressionException {
        XPath xpath = XPathFactory.newInstance().newXPath();
        Map<String, String> variables = Map.of("sku", sku);
        xpath.setXPathVariableResolver(variable -> variables.get(variable.getLocalPart()));
        return xpath.evaluateExpression("/catalog/product[@sku = $sku]/name", catalog, String.class); // [9]
    }

    public static String toHtml(String xml) throws TransformerException {
        StringWriter html = new StringWriter();
        TO_HTML.newTransformer().transform(new StreamSource(new StringReader(xml)), new StreamResult(html));
        return html.toString();
    }

    private static Schema loadSchema() {
        try (InputStream input = CatalogTools.class.getResourceAsStream("catalog.xsd")) {
            return SafeXml.schema().newSchema(new StreamSource(input));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (SAXException e) {
            throw new IllegalStateException("catalog.xsd no es válido", e);
        }
    }

    private static Templates loadTemplates() {
        try (InputStream input = CatalogTools.class.getResourceAsStream("catalog.xsl")) {
            return SafeXml.transformer().newTemplates(new StreamSource(input));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (TransformerException e) {
            throw new IllegalStateException("catalog.xsl no es válido", e);
        }
    }
}
