package ro.nono.calculnote;

import java.util.ArrayList;
import java.util.List;

final class GradeCalculator {
    private GradeCalculator() {}

    static Result calculate(int currentGrade, int desiredAverage, int additionalGrades) {
        double minimumTotal = (desiredAverage - 0.5) * (additionalGrades + 1) - currentGrade;
        int baseGrade = (int) Math.floor(minimumTotal / additionalGrades);
        int higherGradeCount = (int) Math.ceil(minimumTotal - (double) baseGrade * additionalGrades);

        if (baseGrade > 10 || (baseGrade == 10 && higherGradeCount != 0)) {
            return null;
        }

        List<Integer> grades = new ArrayList<>();
        grades.add(currentGrade);
        for (int i = 0; i < higherGradeCount; i++) {
            grades.add(baseGrade + 1);
        }
        for (int i = 0; i < additionalGrades - higherGradeCount; i++) {
            grades.add(baseGrade);
        }

        double sum = 0;
        for (int grade : grades) {
            sum += grade;
        }
        return new Result(grades, sum / grades.size());
    }

    static final class Result {
        final List<Integer> grades;
        final double average;

        Result(List<Integer> grades, double average) {
            this.grades = grades;
            this.average = average;
        }
    }
}
