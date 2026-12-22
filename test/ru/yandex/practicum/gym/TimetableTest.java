package ru.yandex.practicum.gym;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TimetableTest {

    private final Group group = new Group("Acrobatics", Age.CHILD, 60);

    private final Coach coach = new Coach("Ivanov", "Ivan", "Ivanovich");

    private TrainingSession createSession(Coach trainer, DayOfWeek day,
                                          int hours, int minutes) {
        return new TrainingSession(
                group, trainer, day, new TimeOfDay(hours, minutes));
    }

    @Test
    void testGetTrainingSessionsForDaySingleSession() {
        Timetable timetable = new Timetable();

        TrainingSession session =
                createSession(coach, DayOfWeek.MONDAY, 13, 0);

        timetable.addNewTrainingSession(session);

        Assertions.assertEquals(List.of(session),
                timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY));

        Assertions.assertTrue(
                timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY).isEmpty());
    }

    @Test
    void testGetTrainingSessionsForDayMultipleSessions() {
        Timetable timetable = new Timetable();

        TrainingSession first =
                createSession(coach, DayOfWeek.THURSDAY, 13, 0);

        TrainingSession second =
                createSession(coach, DayOfWeek.THURSDAY, 20, 0);

        TrainingSession monday =
                createSession(coach, DayOfWeek.MONDAY, 13, 0);

        TrainingSession saturday =
                createSession(coach, DayOfWeek.SATURDAY, 10, 0);

        timetable.addNewTrainingSession(second);
        timetable.addNewTrainingSession(monday);
        timetable.addNewTrainingSession(first);
        timetable.addNewTrainingSession(saturday);

        Assertions.assertEquals(List.of(first, second),
                timetable.getTrainingSessionsForDay(DayOfWeek.THURSDAY));

        Assertions.assertEquals(List.of(monday),
                timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY));

        Assertions.assertTrue(
                timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY).isEmpty());
    }

    @Test
    void testGetTrainingSessionsForDayAndTime() {
        Timetable timetable = new Timetable();

        TrainingSession session =
                createSession(coach, DayOfWeek.MONDAY, 13, 0);

        timetable.addNewTrainingSession(session);

        Assertions.assertEquals(List.of(session),
                timetable.getTrainingSessionsForDayAndTime(
                        DayOfWeek.MONDAY, new TimeOfDay(13, 0)));

        Assertions.assertTrue(
                timetable.getTrainingSessionsForDayAndTime(
                        DayOfWeek.MONDAY, new TimeOfDay(14, 0)).isEmpty());
    }

    @Test
    void testEmptyTimetable() {
        Timetable timetable = new Timetable();

        Assertions.assertTrue(
                timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY).isEmpty());

        Assertions.assertTrue(
                timetable.getTrainingSessionsForDayAndTime(
                        DayOfWeek.MONDAY, new TimeOfDay(10, 0)).isEmpty());
    }

    @Test
    void testMultipleSessionsAtSameTime() {
        Timetable timetable = new Timetable();

        Coach anotherCoach = new Coach("Petrov", "Petr", "Petrovich");

        TrainingSession first =
                createSession(coach, DayOfWeek.FRIDAY, 12, 0);

        TrainingSession second =
                createSession(anotherCoach, DayOfWeek.FRIDAY, 12, 0);

        timetable.addNewTrainingSession(first);
        timetable.addNewTrainingSession(second);

        Assertions.assertEquals(List.of(first, second),
                timetable.getTrainingSessionsForDayAndTime(
                        DayOfWeek.FRIDAY, new TimeOfDay(12, 0)));

        Assertions.assertEquals(2,
                timetable.getTrainingSessionsForDay(DayOfWeek.FRIDAY).size());
    }

    @Test
    void testSortingByHoursAndMinutes() {
        Timetable timetable = new Timetable();

        TrainingSession first =
                createSession(coach, DayOfWeek.SUNDAY, 9, 15);

        TrainingSession second =
                createSession(coach, DayOfWeek.SUNDAY, 9, 45);

        TrainingSession third =
                createSession(coach, DayOfWeek.SUNDAY, 10, 0);

        timetable.addNewTrainingSession(third);
        timetable.addNewTrainingSession(second);
        timetable.addNewTrainingSession(first);

        Assertions.assertEquals(List.of(first, second, third),
                timetable.getTrainingSessionsForDay(DayOfWeek.SUNDAY));
    }

    @Test
    void testCountByCoachesEmpty() {
        Timetable timetable = new Timetable();

        Assertions.assertTrue(timetable.getCountByCoaches().isEmpty());
    }

    @Test
    void testCountByCoachesSortedDescending() {
        Timetable timetable = new Timetable();

        Coach coach2 = new Coach("Petrov", "Petr", "Petrovich");
        Coach coach3 = new Coach("Sidorov", "Oleg", "Olegovich");

        timetable.addNewTrainingSession(
                createSession(coach2, DayOfWeek.MONDAY, 10, 0));

        timetable.addNewTrainingSession(
                createSession(coach, DayOfWeek.MONDAY, 11, 0));

        timetable.addNewTrainingSession(
                createSession(coach, DayOfWeek.TUESDAY, 12, 0));

        timetable.addNewTrainingSession(
                createSession(coach, DayOfWeek.FRIDAY, 13, 0));

        timetable.addNewTrainingSession(
                createSession(coach3, DayOfWeek.SATURDAY, 14, 0));

        timetable.addNewTrainingSession(
                createSession(coach2, DayOfWeek.SUNDAY, 15, 0));

        Map<Coach, Integer> result = timetable.getCountByCoaches();

        Assertions.assertEquals(3, result.size());

        Assertions.assertEquals(List.of(coach, coach2, coach3),
                new ArrayList<>(result.keySet()));

        Assertions.assertEquals(List.of(3, 2, 1),
                new ArrayList<>(result.values()));
    }

    @Test
    void testCountByCoachesWithSameFullName() {
        Timetable timetable = new Timetable();

        Coach duplicateCoach =
                new Coach("Ivanov", "Ivan", "Ivanovich");

        timetable.addNewTrainingSession(
                createSession(coach, DayOfWeek.MONDAY, 10, 0));

        timetable.addNewTrainingSession(
                createSession(duplicateCoach, DayOfWeek.MONDAY, 11, 0));

        Map<Coach, Integer> result = timetable.getCountByCoaches();

        Assertions.assertEquals(1, result.size());

        Assertions.assertEquals(List.of(2),
                new ArrayList<>(result.values()));
    }
}
