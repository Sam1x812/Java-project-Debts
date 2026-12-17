package ru.ithub.notify.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Готовое уведомление по одному студенту:
 * студент + список дисциплин + контакт родителя (может быть null).
 */
public class Notification {

    private Student student;
    private ParentContact contact;
    private List<DisciplineResult> disciplines = new ArrayList<>();
    private String reportDate; // дата в шапке письма, например 15.12.2026

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public ParentContact getContact() {
        return contact;
    }

    public void setContact(ParentContact contact) {
        this.contact = contact;
    }

    public List<DisciplineResult> getDisciplines() {
        return disciplines;
    }

    public void setDisciplines(List<DisciplineResult> disciplines) {
        this.disciplines = disciplines;
    }

    public String getReportDate() {
        return reportDate;
    }

    public void setReportDate(String reportDate) {
        this.reportDate = reportDate;
    }
}
