package src;

import java.io.IOException;

public class Main {

    public static void main(String[] args){
        try {
            Phonebook phonebook = Phonebook.FromFile("./resources/phonebook.txt");
            System.out.println(phonebook);
            System.out.println(phonebook.getNumber("Lisanne Van Aart"));

            System.out.println();

            phonebook.sort();
            System.out.println(phonebook);

        } catch (IOException ex) {
            System.out.println("Could not load phonebook.");
        }
    }

}

