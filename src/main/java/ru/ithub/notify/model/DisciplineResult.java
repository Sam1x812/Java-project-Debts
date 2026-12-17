package ru.ithub.notify.model;

/**
 * Результат по одной дисциплине для одного студента.
 * Эти поля потом идут в таблицу PDF-уведомления.
 */
public class DisciplineResult {

    private String disciplineName;
    private String disciplineCode;

    // Колонки как в примере PDF
    private int startedControlPoints;   // прошло КТ
    private int passedControlPoints;    // зачтено КТ
    private int waitingControlPoints;   // на проверке
    private int debtControlPoints;      // долговые КТ
    private int availablePoints;        // доступно баллов
    private int earnedPoints;           // набрано баллов

    public String getDisciplineName() {
        return disciplineName;
    }

    public void setDisciplineName(String disciplineName) {
        this.disciplineName = disciplineName;
    }

    public String getDisciplineCode() {
        return disciplineCode;
    }

    public void setDisciplineCode(String disciplineCode) {
        this.disciplineCode = disciplineCode;
    }

    public int getStartedControlPoints() {
        return startedControlPoints;
    }

    public void setStartedControlPoints(int startedControlPoints) {
        this.startedControlPoints = startedControlPoints;
    }

    public int getPassedControlPoints() {
        return passedControlPoints;
    }

    public void setPassedControlPoints(int passedControlPoints) {
        this.passedControlPoints = passedControlPoints;
    }

    public int getWaitingControlPoints() {
        return waitingControlPoints;
    }

    public void setWaitingControlPoints(int waitingControlPoints) {
        this.waitingControlPoints = waitingControlPoints;
    }

    public int getDebtControlPoints() {
        return debtControlPoints;
    }

    public void setDebtControlPoints(int debtControlPoints) {
        this.debtControlPoints = debtControlPoints;
    }

    public int getAvailablePoints() {
        return availablePoints;
    }

    public void setAvailablePoints(int availablePoints) {
        this.availablePoints = availablePoints;
    }

    public int getEarnedPoints() {
        return earnedPoints;
    }

    public void setEarnedPoints(int earnedPoints) {
        this.earnedPoints = earnedPoints;
    }
}
