package dev.raul.oskar.learning.java.xmltext;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.function.Consumer;
import java.util.stream.Stream;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

/** El mismo catálogo leído de las tres formas: DOM (todo en memoria), SAX (te llaman) y StAX (tú pides). */
public final class CatalogXml {

    public record Product(String sku, String name, BigDecimal price) {
    }

    private CatalogXml() {
    }

    public static void write(OutputStream output, Stream<Product> products) throws XMLStreamException {
        XMLStreamWriter xml = XMLOutputFactory.newInstance().createXMLStreamWriter(output, "UTF-8");
        xml.writeStartDocument("UTF-8", "1.0");
        xml.writeStartElement("catalog");
        for (Product product : (Iterable<Product>) products::iterator) {
            xml.writeStartElement("product");
            xml.writeAttribute("sku", product.sku());
            xml.writeStartElement("name");
            xml.writeCharacters(product.name()); // escapa <, > y &: por eso no se arma XML pegando textos
            xml.writeEndElement();
            xml.writeStartElement("price");
            xml.writeCharacters(product.price().toPlainString());
            xml.writeEndElement();
            xml.writeEndElement();
        }
        xml.writeEndDocument();
        xml.close();
    }

    /** DOM: el documento entero como árbol. Cómodo para navegar y modificar; ocupa varias veces lo que el archivo. */
    public static void readDom(InputStream input, Consumer<Product> consumer)
            throws IOException, SAXException, ParserConfigurationException {
        Document document = SafeXml.dom().newDocumentBuilder().parse(input);
        for (var node = document.getDocumentElement().getFirstChild(); node != null; node = node.getNextSibling()) {
            if (node instanceof Element product) { // entre elementos hay nodos de texto con los espacios
                consumer.accept(new Product(product.getAttribute("sku"),
                        product.getElementsByTagName("name").item(0).getTextContent(),
                        new BigDecimal(product.getElementsByTagName("price").item(0).getTextContent())));
            }
        }
    }

    /** SAX: el parser llama a los métodos del handler, y el estado entre llamadas lo guardas tú. */
    public static void readSax(InputStream input, Consumer<Product> consumer)
            throws IOException, SAXException, ParserConfigurationException {
        SafeXml.sax().newSAXParser().parse(input, new DefaultHandler() {
            private final StringBuilder text = new StringBuilder();
            private String sku;
            private String name;

            @Override
            public void startElement(String uri, String localName, String qName, Attributes attributes) {
                text.setLength(0);
                if (localName.equals("product")) {
                    sku = attributes.getValue("sku");
                }
            }

            @Override
            public void characters(char[] chars, int start, int length) {
                text.append(chars, start, length); // un mismo texto puede llegar en varias llamadas
            }

            @Override
            public void endElement(String uri, String localName, String qName) {
                switch (localName) {
                    case "name" -> name = text.toString();
                    case "price" -> consumer.accept(new Product(sku, name, new BigDecimal(text.toString())));
                    default -> {
                    }
                }
            }
        });
    }

    /** StAX: un cursor que avanzas tú, así que puedes parar cuando quieras. */
    public static void readStax(InputStream input, Consumer<Product> consumer) throws XMLStreamException {
        XMLStreamReader xml = SafeXml.stax().createXMLStreamReader(input);
        String sku = null;
        String name = null;
        while (xml.hasNext()) {
            if (xml.next() == XMLStreamConstants.START_ELEMENT) {
                switch (xml.getLocalName()) {
                    case "product" -> sku = xml.getAttributeValue(null, "sku");
                    case "name" -> name = xml.getElementText(); // junta los trozos por ti
                    case "price" -> consumer.accept(new Product(sku, name, new BigDecimal(xml.getElementText())));
                    default -> {
                    }
                }
            }
        }
        xml.close(); // no cierra el InputStream
    }
}
