package ru.yandex.practicum.gym;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Timetable {

    private final Map<DayOfWeek, List<TrainingSession>> timetable =
            new EnumMap<>(DayOfWeek.class);

    private final Map<DayOfWeek, Map<Integer, List<TrainingSession>>> sessionsByTime =
            new EnumMap<>(DayOfWeek.class);

    public void addNewTrainingSession(TrainingSession trainingSession) {
        DayOfWeek day = trainingSession.getDayOfWeek();
        int time = toMinutes(trainingSession.getTimeOfDay());

        List<TrainingSession> daySessions =
                timetable.computeIfAbsent(day, key -> new ArrayList<>());

        daySessions.add(trainingSession);
        daySessions.sort(Comparator.comparingInt(
                session -> toMinutes(session.getTimeOfDay())));

        sessionsByTime
                .computeIfAbsent(day, key -> new HashMap<>())
                .computeIfAbsent(time, key -> new ArrayList<>())
                .add(trainingSession);
    }

    public List<TrainingSession> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        return Collections.unmodifiableList(
                timetable.getOrDefault(dayOfWeek, Collections.emptyList()));
    }

    public List<TrainingSession> getTrainingSessionsForDayAndTime(
            DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {

        Map<Integer, List<TrainingSession>> daySessions =
                sessionsByTime.get(dayOfWeek);

        if (daySessions == null) {
            return Collections.emptyList();
        }

        return Collections.unmodifiableList(
                daySessions.getOrDefault(
                        toMinutes(timeOfDay), Collections.emptyList()));
    }

    public Map<Coach, Integer> getCountByCoaches() {
        Comparator<Coach> coachComparator = Comparator
                .comparing(Coach::getSurname)
                .thenComparing(Coach::getName)
                .thenComparing(Coach::getMiddleName);

        Map<Coach, Integer> counts = new TreeMap<>(coachComparator);

        for (List<TrainingSession> sessions : timetable.values()) {
            for (TrainingSession session : sessions) {
                Coach coach = session.getCoach();
                counts.put(coach, counts.getOrDefault(coach, 0) + 1);
            }
        }

        List<Map.Entry<Coach, Integer>> entries =
                new ArrayList<>(counts.entrySet());

        entries.sort((first, second) ->
                Integer.compare(second.getValue(), first.getValue()));

        Map<Coach, Integer> result = new LinkedHashMap<>();

        for (Map.Entry<Coach, Integer> entry : entries) {
            result.put(entry.getKey(), entry.getValue());
        }

        return result;
    }

    private int toMinutes(TimeOfDay timeOfDay) {
        return timeOfDay.getHours() * 60 + timeOfDay.getMinutes();
    }
}
