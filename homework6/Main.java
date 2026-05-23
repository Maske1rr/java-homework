import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        CsvParser parser = new CsvParser();
        
        List<Person> people = new ArrayList<>();
        people.add(new Person(1, "Ivan Ivanov", 25));
        people.add(new Person(2, "Maria Petrova", 30));
        people.add(new Person(3, "John Doe", 35));
        
        parser.saveToCsv("people.csv", people, Person.class);
        
        List<Person> loadedPeople = parser.parseFromCsv("people.csv", Person.class);
        
        for (int i = 0; i < loadedPeople.size(); i++) {
            System.out.println(loadedPeople.get(i));
        }
    }
}