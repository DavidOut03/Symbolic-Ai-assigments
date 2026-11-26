package src;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

public class Phonebook {


    Vector<Person> people;

    public Phonebook(Vector<Person> people) {
        this.people = people;
    }

    public String getNumber(String name) {
        Person person = null;

        for (Person p : people) {
            if(!p.name.equals(name))
                continue;
            person = p;
            break;
        }

        return person == null ? null : person.number;
    }

    public void sort() {
        people = sort(people);
    }

    private Vector<Person> sort(Vector <Person> toSort) {
        Vector<Person> sorted = new Vector<>();

        Person smallest = null;

        // Loop over each person to sort and update the smallest when the current person is smaller that the current 'smallest' person.
        for (Person person : toSort) {
            if(smallest == null) {
                smallest = person;
                continue;
            }

            if(isSmaller(person.name, smallest.name))
                smallest = person;
        }

        // When loop is done remove the person from the toSort list and append to the sorted array.
        toSort.remove(smallest);
        sorted.add(smallest);

        // If there are still people to sort, recurse so it appends those to the sorted list after the local smallest one before returning the sorted list.
        if(!toSort.isEmpty())
            sorted.addAll(sort(toSort));

        return sorted;
    }

    public static boolean isSmaller(String s1, String s2) {
        // Only characters which can be compared should be indexed, to prevent index out of bound errors.
        var n = Math.min(s1.length(), s2.length());

        // To find the alphabetically smaller string we can compare characters.
        for (var i = 0; i < n; i++) {
            char c1 = s1.charAt(i);
            char c2 = s2.charAt(i);


            if(c1 < c2)
                return true;

            if(c1 > c2)
                return false;

            // When character codes are the same continue to next character
        }

        // When comparable characters are the same the shortest string should be before larger string
        return s1.length() < s2.length();
    }

    @Override
    public String toString() {
        StringBuilder returned = new StringBuilder();

        for (Person person : this.people) {
            returned.append(person.name).append(", ").append(person.number).append("\n");
        }
        return returned.toString();
    }

    public static Phonebook FromFile(String filePath) throws IOException {
        try(RandomAccessFile file = new RandomAccessFile(filePath, "r")) {
            List<String> lines = new ArrayList<>();

           String line = file.readLine();
            while (line != null) {
                lines.add(line);
                line = file.readLine();
            }

            // Yes i know about the Stream API, i could use a for loop here but this is much more readable. It is just for mapping the line to a person.
            List<Person> people = lines.stream().map(Phonebook::DesearializePerson).toList();
            return new Phonebook(new Vector<>(people));
        }
    }

    private static Person DesearializePerson(String row) {
        var columns = row.split(",");
        var name = columns[0];
        var number = columns[1];

        return new Person(name, number);
    }

}
