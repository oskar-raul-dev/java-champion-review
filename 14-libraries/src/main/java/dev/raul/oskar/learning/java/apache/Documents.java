package dev.raul.oskar.learning.java.apache;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;

/** Excel con POI, PDF con PDFBox, y Tika para reconocer y leer los dos. */
public final class Documents {

    /** Es seguro entre hilos y caro de crear: uno por aplicación. */
    private static final Tika TIKA = new Tika();

    private Documents() {
    }

    /** Una hoja con el catálogo y el total como fórmula. */
    public static void spreadsheet(Path target, List<Catalog.Product> products) throws IOException {
        try (XSSFWorkbook book = new XSSFWorkbook(); OutputStream out = Files.newOutputStream(target)) {
            CellStyle money = book.createCellStyle();
            money.setDataFormat(book.createDataFormat().getFormat("#,##0.00"));
            Sheet sheet = book.createSheet("Catálogo");
            for (Catalog.Product p : products) {
                Row row = sheet.createRow(sheet.getPhysicalNumberOfRows());
                row.createCell(0).setCellValue(p.sku());
                row.createCell(1).setCellValue(p.name());
                row.createCell(2).setCellValue(p.price().doubleValue()); // Excel solo tiene double
                row.getCell(2).setCellStyle(money);
            }
            sheet.createRow(products.size()).createCell(2).setCellFormula("SUM(C1:C" + products.size() + ")");
            book.getCreationHelper().createFormulaEvaluator().evaluateAll(); // sin esto, el valor guardado es 0
            book.write(out);
        }
    }

    public static void pdf(Path target, List<String> lines) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.beginText();
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                content.setLeading(16);
                content.newLineAtOffset(50, 720); // el origen es la esquina de abajo a la izquierda
                for (String line : lines) {
                    content.showText(line);
                    content.newLine();
                }
                content.endText();
            }
            document.save(target.toFile());
        }
    }

    /** El tipo real del archivo, por su contenido: la extensión la elige quien lo sube. */
    public static String type(Path file) throws IOException {
        return TIKA.detect(file);
    }

    /** El texto de cualquier formato con parser en el classpath. Ojo: se corta en {@code getMaxStringLength()}. */
    public static String text(Path file) throws IOException {
        try {
            return TIKA.parseToString(file);
        } catch (TikaException e) {
            throw new IOException("No se pudo leer " + file, e);
        }
    }

    static int textLimit() {
        return TIKA.getMaxStringLength();
    }
}
