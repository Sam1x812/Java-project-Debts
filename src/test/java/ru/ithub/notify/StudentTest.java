package ru.ithub.notify;

import org.junit.jupiter.api.Test;
import ru.ithub.notify.model.ParentContact;
import ru.ithub.notify.model.Student;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Простые тесты — чтобы тестер/backend видели, как запускать JUnit в IDEA.
 * Правой кнопкой по классу → Run 'StudentTest'.
 */
public class StudentTest {

    @Test
    void fullNameSobiraetsyaIzChastej() {
        Student s = new Student("Иванов", "Дмитрий", "Дмитриевич", "3ВР/24");
        assertEquals("Иванов Дмитрий Дмитриевич", s.getFullName());
    }

    @Test
    void zaglushkaPochtyNeSchitaetsyaNastoyaschej() {
        ParentContact c = new ParentContact();
        c.setParentEmail("вставьте что-то для тестирования");
        assertFalse(c.hasRealEmail());
    }

    @Test
    void normalnayaPochtaOk() {
        ParentContact c = new ParentContact();
        c.setParentEmail("test@example.com");
        assertTrue(c.hasRealEmail());
    }
}
