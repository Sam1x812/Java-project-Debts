package ru.ithub.notify;

import org.junit.jupiter.api.Test;
import ru.ithub.notify.model.ParentContact;
import ru.ithub.notify.model.Student;
import ru.ithub.notify.parser.DebtParser;
import ru.ithub.notify.parser.PerformanceParser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Юнит-тесты моделей и ключа склейки Excel (ФИО|группа).
 * IDEA: правой кнопкой по классу → Run 'StudentTest'.
 * Maven: mvn test
 */
public class StudentTest {

    @Test
    void fullNameSobiraetsyaIzChastej() {
        Student s = new Student("Иванов", "Дмитрий", "Дмитриевич", "3ВР/24");
        assertEquals("Иванов Дмитрий Дмитриевич", s.getFullName());
    }

    @Test
    void klyuchSklejkiFioIGruppa() {
        Student s = new Student("Иванов", "Дмитрий", "Дмитриевич", "3ВР/24");
        assertEquals("Иванов Дмитрий Дмитриевич|3ВР/24", PerformanceParser.key(s));
        assertEquals(
                "Иванов Дмитрий Дмитриевич|3ВР/24",
                PerformanceParser.key("Иванов", "Дмитрий", "Дмитриевич", "3ВР/24")
        );
    }

    @Test
    void studentIzKlyuchaObratno() {
        String key = "Копин Антон Львович|3ВР/24";
        Student s = DebtParser.studentFromKey(key);
        assertEquals("Копин", s.getLastName());
        assertEquals("Антон", s.getFirstName());
        assertEquals("Львович", s.getMiddleName());
        assertEquals("3ВР/24", s.getGroup());
        assertEquals(key, PerformanceParser.key(s));
    }

    @Test
    void zaglushkaPochtyNeSchitaetsyaNastoyaschej() {
        ParentContact c = new ParentContact();
        c.setParentEmail("вставьте что-то для тестирования");
        assertFalse(c.hasRealEmail());
    }

    @Test
    void pustayaIBezSobakiNePochta() {
        ParentContact empty = new ParentContact();
        empty.setParentEmail("");
        assertFalse(empty.hasRealEmail());

        ParentContact blank = new ParentContact();
        blank.setParentEmail("   ");
        assertFalse(blank.hasRealEmail());

        ParentContact noAt = new ParentContact();
        noAt.setParentEmail("roditel.example.com");
        assertFalse(noAt.hasRealEmail());

        ParentContact nil = new ParentContact();
        assertFalse(nil.hasRealEmail());
    }

    @Test
    void normalnayaPochtaOk() {
        ParentContact c = new ParentContact();
        c.setParentEmail("test@example.com");
        assertTrue(c.hasRealEmail());
    }
}
