package ru.yandex.practicum.gym;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Timetable {

    private static final Comparator<TimeOfDay> TIME_COMPARATOR =
            Comparator.comparingInt(TimeOfDay::getHours)
                    .thenComparingInt(TimeOfDay::getMinutes);

    private final Map<DayOfWeek, TreeMap<TimeOfDay, List<TrainingSession>>> timetable =
            new HashMap<>();

    public void addNewTrainingSession(TrainingSession trainingSession) {
        timetable
                .computeIfAbsent(trainingSession.getDayOfWeek(),
                        day -> new TreeMap<>(TIME_COMPARATOR))
                .compute(trainingSession.getTimeOfDay(), (time, existing) -> {
                    List<TrainingSession> sessions = existing == null
                            ? new ArrayList<>() : new ArrayList<>(existing);
                    sessions.add(trainingSession);
                    return Collections.unmodifiableList(sessions);
                });
    }

    public Collection<List<TrainingSession>> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        TreeMap<TimeOfDay, List<TrainingSession>> dailySessions = timetable.get(dayOfWeek);
        if (dailySessions == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableCollection(dailySessions.values());
    }

    public List<TrainingSession> getTrainingSessionsForDayAndTime(
            DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        TreeMap<TimeOfDay, List<TrainingSession>> dailySessions = timetable.get(dayOfWeek);
        if (dailySessions == null) {
            return Collections.emptyList();
        }
        return dailySessions.getOrDefault(timeOfDay, Collections.emptyList());
    }

    public Map<Coach, Integer> getCountByCoaches() {
        Comparator<Coach> coachComparator = Comparator
                .comparing(Coach::getSurname)
                .thenComparing(Coach::getName)
                .thenComparing(Coach::getMiddleName);

        Map<Coach, Integer> counts = new TreeMap<>(coachComparator);

        for (TreeMap<TimeOfDay, List<TrainingSession>> day : timetable.values()) {
            for (List<TrainingSession> sessions : day.values()) {
                for (TrainingSession session : sessions) {
                    Coach coach = session.getCoach();
                    counts.put(coach, counts.getOrDefault(coach, 0) + 1);
                }
            }
        }

        List<Map.Entry<Coach, Integer>> entries = new ArrayList<>(counts.entrySet());
        entries.sort((first, second) ->
                Integer.compare(second.getValue(), first.getValue()));

        Map<Coach, Integer> result = new LinkedHashMap<>();
        for (Map.Entry<Coach, Integer> entry : entries) {
            result.put(entry.getKey(), entry.getValue());
        }
        return result;
    }
}
