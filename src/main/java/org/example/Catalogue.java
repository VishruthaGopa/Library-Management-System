package org.example;

import java.util.ArrayList;

public class Catalogue {
    ArrayList<Book> catalogue;

    public Catalogue(){
        catalogue = new ArrayList<Book>();
    }

    Book getBook(int index){
        return new Book("", "");
    }

    public int getCatalogueSize(){
        return 0;
    }
}
