package dev.tbertie.scenario1_document;


import java.util.ArrayList;
import java.util.List;

interface DocProduct {
    void open();
    void save();
}


class PdfDocument implements DocProduct {
    @Override
    public void open() { System.out.println("Opening PDF document"); }
    @Override
    public void save() { System.out.println("Saving PDF document"); }
}

class WordDocument implements DocProduct {
    @Override
    public void open() { System.out.println("Opening Word document"); }
    @Override
    public void save() { System.out.println("Saving Word document"); }
}

class SpreadsheetDocument implements DocProduct {
    @Override
    public void open() { System.out.println("Opening Spreadsheet document"); }
    @Override
    public void save() { System.out.println("Saving Spreadsheet document"); }
}


// --- Decorator Pattern ---

abstract class DocDecorator implements DocProduct {
    protected final DocProduct wrapped;
    DocDecorator(DocProduct wrapped) { this.wrapped = wrapped; }
}

class LoggingDecorator extends DocDecorator {
    LoggingDecorator(DocProduct wrapped) { super(wrapped); }
    @Override
    public void open() {
        System.out.println("[LOG] open() called");
        wrapped.open();
    }
    @Override
    public void save() {
        System.out.println("[LOG] save() called");
        wrapped.save();
    }
}

class EncryptedDecorator extends DocDecorator {
    EncryptedDecorator(DocProduct wrapped) { super(wrapped); }
    @Override
    public void open() {
        System.out.println("[ENCRYPT] Decrypting document");
        wrapped.open();
    }
    @Override
    public void save() {
        wrapped.save();
        System.out.println("[ENCRYPT] Encrypting document");
    }
}

// --- Factory Method Pattern ---

abstract class DocCreator {
    public abstract DocProduct createNewDocument();
}

class PdfCreator extends DocCreator {
    @Override
    public DocProduct createNewDocument() { return new PdfDocument(); }
}

class WordCreator extends DocCreator {
    @Override
    public DocProduct createNewDocument() { return new WordDocument(); }
}

class SpreadsheetCreator extends DocCreator {
    @Override
    public DocProduct createNewDocument() { return new SpreadsheetDocument(); }
}


// Runner
public class DocumentSolution {
    public static void main(String[] args) {
        // Factory Method: each creator decides which product to instantiate
        List<DocCreator> creators = new ArrayList<>();
        creators.add(new PdfCreator());
        creators.add(new WordCreator());
        creators.add(new SpreadsheetCreator());

        System.out.println("=== Plain documents ===");
        for (DocCreator creator : creators) {
            DocProduct doc = creator.createNewDocument();
            doc.open();
            doc.save();
            System.out.println();
        }

        // Decorator: wrap an existing product with extra behaviour at runtime
        System.out.println("=== Logged PDF ===");
        DocProduct loggedPdf = new LoggingDecorator(new PdfCreator().createNewDocument());
        loggedPdf.open();
        loggedPdf.save();
        System.out.println();

        System.out.println("=== Encrypted + Logged Word doc ===");
        DocProduct encryptedLoggedWord = new LoggingDecorator(
                new EncryptedDecorator(new WordCreator().createNewDocument()));
        encryptedLoggedWord.open();
        encryptedLoggedWord.save();
    }
}
