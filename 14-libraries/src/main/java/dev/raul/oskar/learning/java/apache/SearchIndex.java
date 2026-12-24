package dev.raul.oskar.learning.java.apache;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.LowerCaseFilter;
import org.apache.lucene.analysis.StopFilter;
import org.apache.lucene.analysis.TokenStream;
import org.apache.lucene.analysis.Tokenizer;
import org.apache.lucene.analysis.es.SpanishAnalyzer;
import org.apache.lucene.analysis.es.SpanishPluralStemFilter;
import org.apache.lucene.analysis.miscellaneous.ASCIIFoldingFilter;
import org.apache.lucene.analysis.standard.StandardTokenizer;
import org.apache.lucene.analysis.tokenattributes.CharTermAttribute;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.index.MultiTerms;
import org.apache.lucene.index.Term;
import org.apache.lucene.index.Terms;
import org.apache.lucene.index.TermsEnum;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.store.ByteBuffersDirectory;
import org.apache.lucene.store.Directory;

/** Un índice invertido con Lucene: de cada término, los documentos que lo tienen. En memoria, para verlo por dentro. */
public final class SearchIndex implements AutoCloseable {

    private final Analyzer analyzer;
    private final Directory directory = new ByteBuffersDirectory();
    private final IndexWriter writer;

    public SearchIndex() throws IOException {
        this(shopAnalyzer());
    }

    /** Con otro analyzer. El índice lo cierra al cerrarse. */
    public SearchIndex(Analyzer analyzer) throws IOException {
        this.analyzer = analyzer;
        writer = new IndexWriter(directory, new IndexWriterConfig(analyzer));
        writer.commit(); // para poder buscar en un índice vacío
    }

    /**
     * Minúsculas, sin palabras vacías, sin acentos y en singular. El {@link SpanishAnalyzer} de serie recorta más y
     * separa "café" de "cafés": quien busca en singular no encuentra el plural.
     */
    public static Analyzer shopAnalyzer() {
        return new Analyzer() {
            @Override
            protected TokenStreamComponents createComponents(String field) {
                Tokenizer words = new StandardTokenizer();
                TokenStream stream = new StopFilter(new LowerCaseFilter(words), SpanishAnalyzer.getDefaultStopSet());
                return new TokenStreamComponents(words, new SpanishPluralStemFilter(new ASCIIFoldingFilter(stream)));
            }
        };
    }

    public record Hit(String id, float score) {
    }

    /** Agrega o reemplaza: Lucene no edita un documento, borra el viejo y escribe otro. */
    public void put(String id, String text) throws IOException {
        Document document = new Document();
        document.add(new StringField("id", id, Field.Store.YES));   // tal cual, sin analizar
        document.add(new TextField("text", text, Field.Store.NO));  // analizado; el original no se guarda
        writer.updateDocument(new Term("id", id), document);
    }

    /** Hace visible lo escrito a las búsquedas que se abran después. */
    public void commit() throws IOException {
        writer.commit();
    }

    /** Busca palabras sueltas; los operadores que escriba el usuario ({@code *}, {@code :}, {@code (}) se escapan. */
    public List<Hit> search(String words, int limit) throws IOException {
        try (DirectoryReader reader = DirectoryReader.open(directory)) {
            IndexSearcher searcher = new IndexSearcher(reader);
            List<Hit> hits = new ArrayList<>();
            for (ScoreDoc hit : searcher.search(query(words), limit).scoreDocs) {
                hits.add(new Hit(searcher.storedFields().document(hit.doc).get("id"), hit.score));
            }
            return hits;
        }
    }

    /** Por qué un documento quedó con su puntaje: BM25 desarmado. */
    public String explain(String words, String id) throws IOException {
        try (DirectoryReader reader = DirectoryReader.open(directory)) {
            IndexSearcher searcher = new IndexSearcher(reader);
            for (ScoreDoc hit : searcher.search(query(words), Math.max(1, reader.maxDoc())).scoreDocs) {
                if (searcher.storedFields().document(hit.doc).get("id").equals(id)) {
                    return searcher.explain(query(words), hit.doc).toString();
                }
            }
            return "no coincide";
        }
    }

    private Query query(String words) {
        try {
            return new QueryParser("text", analyzer).parse(QueryParser.escape(words)); // el mismo analyzer que al indexar
        } catch (ParseException e) {
            throw new IllegalArgumentException("Búsqueda inválida: " + words, e);
        }
    }

    /** Lo que de verdad se guarda de un texto: minúsculas, sin palabras vacías y reducido a una forma común. */
    public List<String> analyze(String text) throws IOException {
        List<String> tokens = new ArrayList<>();
        try (TokenStream stream = analyzer.tokenStream("text", text)) {
            CharTermAttribute term = stream.addAttribute(CharTermAttribute.class);
            stream.reset();
            while (stream.incrementToken()) {
                tokens.add(term.toString());
            }
            stream.end();
        }
        return tokens;
    }

    /** El índice invertido: término → en cuántos documentos está. */
    public Map<String, Integer> terms() throws IOException {
        Map<String, Integer> frequencies = new TreeMap<>();
        try (DirectoryReader reader = DirectoryReader.open(directory)) {
            Terms terms = MultiTerms.getTerms(reader, "text");
            if (terms != null) {
                TermsEnum each = terms.iterator();
                while (each.next() != null) {
                    frequencies.put(each.term().utf8ToString(), each.docFreq());
                }
            }
        }
        return frequencies;
    }

    @Override
    public void close() throws IOException {
        writer.close();
        directory.close();
        analyzer.close();
    }
}
