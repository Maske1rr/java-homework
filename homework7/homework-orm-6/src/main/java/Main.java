import model.Student;
import orm.repository.DBConfig;
import orm.repository.EntityManager;

import java.sql.Connection;

public class Main {

    public static void main(String[] args) {
        try (Connection connection = DBConfig.getConnection()) {
            EntityManager em = new EntityManager(connection);

            em.createTable(Student.class);

            Student s1 = new Student("Иван Иванов", 20, 4.5);
            Student s2 = new Student("Петр Петров", 22, 3.8);
            Student s3 = new Student("Анна Сидорова", 19, 4.9);

            Long id1 = em.save(s1);
            Long id2 = em.save(s2);
            Long id3 = em.save(s3);

            System.out.println(id1);
            System.out.println(id2);
            System.out.println(id3);
        }
        catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

}