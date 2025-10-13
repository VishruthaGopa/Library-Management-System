package org.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LibraryTest {

    @Test
    @DisplayName("Check library catalogue size is 20")
    void RESP_01_test_01(){
        InitializeLibrary library = new InitializeLibrary();
        Catalogue catalogue = library.initializeLibrary();

        int size = catalogue.getCatalogueSize();

        assertEquals(20, size);
    }

    @Test
    @DisplayName("Check library catalogue for valid book numbers 1, 10 and 20 for correct titles and authors.")
    void RESP_01_test_02(){

        InitializeLibrary library = new InitializeLibrary();
        Catalogue catalogue = library.initializeLibrary();

        // Test first book (index 0)
        Book firstBook = catalogue.getBook(0);
        assertEquals("Great Gatsby", firstBook.getTitle());
        assertEquals("F. Scott Fitzgerald", firstBook.getAuthor());

        // Test tenth book (index 9)
        Book tenthBook = catalogue.getBook(9);
        assertEquals("The Hobbit", tenthBook.getTitle());
        assertEquals("J.R.R. Tolkien", tenthBook.getAuthor());

        // Test twentieth book (index 19)
        Book twentiethBook = catalogue.getBook(19);
        assertEquals("1984", twentiethBook.getTitle());
        assertEquals("George Orwell", twentiethBook.getAuthor());
    }

}
