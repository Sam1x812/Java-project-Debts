package ru.ithub.notify.model;

/**
 * Один студент.
 * Ключ для склейки таблиц: фамилия + имя + отчество + группа.
 */
public class Student {

    private String lastName;
    private String firstName;
    private String middleName;
    private String group;

    public Student() {
    }

    public Student(String lastName, String firstName, String middleName, String group) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.middleName = middleName;
        this.group = group;
    }

    /** Полное ФИО одной строкой. */
    public String getFullName() {
        return (lastName + " " + firstName + " " + middleName).trim();
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getMiddleName() {
        return middleName;
    }

    public void setMiddleName(String middleName) {
        this.middleName = middleName;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    @Override
    public String toString() {
        return getFullName() + " (" + group + ")";
    }
}
