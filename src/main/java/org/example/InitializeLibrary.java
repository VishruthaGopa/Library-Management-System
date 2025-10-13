package org.example;

public class InitializeLibrary {

    Catalogue catalogue = new Catalogue();

    public Catalogue initializeLibrary(){
        catalogue.addBook(new Book("Great Gatsby", "F. Scott Fitzgerald"));
        catalogue.addBook(new Book("Little Women", "Louisa May Alcott"));
        catalogue.addBook(new Book("Pride and Prejudice", "Jane Austen"));
        catalogue.addBook(new Book("The Seven Husbands of Evelyn Hugo", "Taylor Jenkins Reid"));
        catalogue.addBook(new Book("Lord of the Flies", "William Golding"));
        catalogue.addBook(new Book("They Both Die at the End", "Adam Silvera"));
        catalogue.addBook(new Book("Brave New World", "Aldous Huxley"));
        catalogue.addBook(new Book("The Handmaid's Tale", "Margaret Atwood"));
        catalogue.addBook(new Book("The Invisible Life of Addie LaRue", "V.E. Schwab"));
        catalogue.addBook(new Book("The Hobbit", "J.R.R. Tolkien"));
        catalogue.addBook(new Book("The Poppy War", "R.F. Kuang"));
        catalogue.addBook(new Book("To Kill a Mockingbird", "Harper Lee"));
        catalogue.addBook(new Book("The Lord of the Rings", "J.R.R. Tolkien"));
        catalogue.addBook(new Book("The Housemaid", "Freida McFadden"));
        catalogue.addBook(new Book("The Song of Achilles", "Madeline Miller"));
        catalogue.addBook(new Book("It Ends With Us", "Colleen Hoover"));
        catalogue.addBook(new Book("Fourth Wing", "Rebecca Yarros"));
        catalogue.addBook(new Book("Six of Crows", "Leigh Bardugo"));
        catalogue.addBook(new Book("Crescent City", "Sarah J. Maas"));
        catalogue.addBook(new Book("1984", "George Orwell"));

        return catalogue;
    }
}
