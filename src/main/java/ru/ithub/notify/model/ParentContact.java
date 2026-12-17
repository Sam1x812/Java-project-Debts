package ru.ithub.notify.model;

/**
 * Контакт заказчика (родителя / законного представителя)
 * из файла Kontakty.xlsx.
 */
public class ParentContact {

    private String studentFullName;
    private String group;
    private String parentFullName;
    private String parentEmail;

    public String getStudentFullName() {
        return studentFullName;
    }

    public void setStudentFullName(String studentFullName) {
        this.studentFullName = studentFullName;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public String getParentFullName() {
        return parentFullName;
    }

    public void setParentFullName(String parentFullName) {
        this.parentFullName = parentFullName;
    }

    public String getParentEmail() {
        return parentEmail;
    }

    public void setParentEmail(String parentEmail) {
        this.parentEmail = parentEmail;
    }

    /** Есть ли нормальная почта (не пустая и не заглушка). */
    public boolean hasRealEmail() {
        if (parentEmail == null || parentEmail.isBlank()) {
            return false;
        }
        String lower = parentEmail.toLowerCase();
        return !lower.contains("вставьте") && lower.contains("@");
    }
}
