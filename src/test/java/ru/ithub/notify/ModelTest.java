package ru.ithub.notify;

import org.junit.jupiter.api.Test;
import ru.ithub.notify.model.DisciplineResult;
import ru.ithub.notify.model.Notification;
import ru.ithub.notify.model.ParentContact;
import ru.ithub.notify.model.Student;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {

    @Test
    void studentGettersSettersAndToString() {
        Student s = new Student();
        s.setLastName("Иванов");
        s.setFirstName("Иван");
        s.setMiddleName("Иванович");
        s.setGroup("3ИС/24");

        assertEquals("Иванов", s.getLastName());
        assertEquals("Иван", s.getFirstName());
        assertEquals("Иванович", s.getMiddleName());
        assertEquals("3ИС/24", s.getGroup());
        assertEquals("Иванов Иван Иванович", s.getFullName());
        assertTrue(s.toString().contains("3ИС/24"));
    }

    @Test
    void parentContactStoresFields() {
        ParentContact c = new ParentContact();
        c.setStudentFullName("Иванов Иван Иванович");
        c.setGroup("3ИС/24");
        c.setParentFullName("Иванова Мария");
        c.setParentEmail("parent@example.com");

        assertEquals("Иванов Иван Иванович", c.getStudentFullName());
        assertEquals("3ИС/24", c.getGroup());
        assertEquals("Иванова Мария", c.getParentFullName());
        assertEquals("parent@example.com", c.getParentEmail());
        assertTrue(c.hasRealEmail());
    }

    @Test
    void disciplineResultStoresScores() {
        DisciplineResult d = new DisciplineResult();
        d.setDisciplineName("Математика");
        d.setDisciplineCode("MAT-1");
        d.setStartedControlPoints(5);
        d.setPassedControlPoints(3);
        d.setWaitingControlPoints(1);
        d.setDebtControlPoints(1);
        d.setAvailablePoints(100);
        d.setEarnedPoints(75);

        assertEquals("Математика", d.getDisciplineName());
        assertEquals("MAT-1", d.getDisciplineCode());
        assertEquals(5, d.getStartedControlPoints());
        assertEquals(3, d.getPassedControlPoints());
        assertEquals(1, d.getWaitingControlPoints());
        assertEquals(1, d.getDebtControlPoints());
        assertEquals(100, d.getAvailablePoints());
        assertEquals(75, d.getEarnedPoints());
    }

    @Test
    void notificationAggregatesData() {
        Student s = new Student("Петров", "Петр", "Петрович", "2ИС/24");
        ParentContact c = new ParentContact();
        c.setParentEmail("parent@example.com");
        DisciplineResult d = new DisciplineResult();
        d.setDisciplineName("Информатика");

        Notification n = new Notification();
        n.setStudent(s);
        n.setContact(c);
        n.setDisciplines(List.of(d));
        n.setReportDate("15.12.2026");

        assertSame(s, n.getStudent());
        assertSame(c, n.getContact());
        assertEquals(1, n.getDisciplines().size());
        assertEquals("Информатика", n.getDisciplines().get(0).getDisciplineName());
        assertEquals("15.12.2026", n.getReportDate());
    }
}
