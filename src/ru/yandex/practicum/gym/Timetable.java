package ru.yandex.practicum.gym;

import java.time.DayOfWeek;
import java.util.*;

public class Timetable {
    private Map<DayOfWeek, TreeMap<TimeOfDay, List<TrainingSession>>> timetable =
            new HashMap<>();
    private Map<Coach, Integer> coachTrainingCount = new HashMap<>();

    public void addNewTrainingSession(TrainingSession trainingSession) {
        DayOfWeek day = trainingSession.getDayOfWeek();
        TimeOfDay time = trainingSession.getTimeOfDay();

        // Проверка на перекрытие
        if (!isTimeSlotAvailable(day, time, trainingSession.getGroup().getDuration())) {
            throw new IllegalArgumentException(
                    "Время уже занято другой тренировкой");
        }

        // Инициализация TreeMap для дня, если её ещё нет
        if (!timetable.containsKey(day)) {
            timetable.put(day, new TreeMap<>(Comparator.comparingInt(TimeOfDay::getHours)
                    .thenComparingInt(TimeOfDay::getMinutes)));
        }

        TreeMap<TimeOfDay, List<TrainingSession>> daySchedule = timetable.get(day);

        // Инициализация списка тренировок для времени, если его ещё нет
        if (!daySchedule.containsKey(time)) {
            daySchedule.put(time, new ArrayList<>());
        }

        List<TrainingSession> sessionsAtTime = daySchedule.get(time);
        // Проверка на дубликат
        if (sessionsAtTime.contains(trainingSession)) {
            throw new IllegalArgumentException("Тренировка уже существует в расписании");
        }

        sessionsAtTime.add(trainingSession);

        // Обновляем счётчик тренировок для тренера
        Coach coach = trainingSession.getCoach();
        coachTrainingCount.put(coach, coachTrainingCount.getOrDefault(coach, 0) + 1);
    }

    // Проверка доступности временного слота с учётом длительности
    private boolean isTimeSlotAvailable(DayOfWeek day, TimeOfDay startTime, int duration) {
        TreeMap<TimeOfDay, List<TrainingSession>> daySchedule = timetable.get(day);
        if (daySchedule == null || daySchedule.isEmpty()) {
            return true;
        }

        TimeOfDay endTime = addMinutesToTime(startTime, duration);

        for (Map.Entry<TimeOfDay, List<TrainingSession>> entry : daySchedule.entrySet()) {
            TimeOfDay existingStartTime = entry.getKey();
            int existingDuration = entry.getValue().get(0).getGroup().getDuration();
            TimeOfDay existingEndTime = addMinutesToTime(existingStartTime, existingDuration);

            // Проверка перекрытия: начало новой тренировки между началом и концом существующей
            // или конец новой тренировки между началом и концом существующей
            if ((startTime.compareTo(existingStartTime) >= 0 &&
                    startTime.compareTo(existingEndTime) < 0) ||
                    (endTime.compareTo(existingStartTime) > 0 &&
                            endTime.compareTo(existingEndTime) <= 0)) {
                return false;
            }
        }
        return true;
    }

    // Вспомогательный метод для расчёта времени окончания
    private TimeOfDay addMinutesToTime(TimeOfDay time, int minutesToAdd) {
        int totalMinutes = time.getHours() * 60 + time.getMinutes() + minutesToAdd;
        int newHours = (totalMinutes / 60) % 24;
        int newMinutes = totalMinutes % 60;
        return new TimeOfDay(newHours, newMinutes);
    }

    public List<TrainingSession> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        List<TrainingSession> result = new ArrayList<>();
        TreeMap<TimeOfDay, List<TrainingSession>> daySchedule = timetable.get(dayOfWeek);

        if (daySchedule != null) {
            for (List<TrainingSession> sessions : daySchedule.values()) {
                result.addAll(sessions);
            }
        }
        return result;
    }

    public List<TrainingSession> getTrainingSessionsForDayAndTime(DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        TreeMap<TimeOfDay, List<TrainingSession>> daySchedule = timetable.get(dayOfWeek);
        if (daySchedule == null) {
            return Collections.emptyList();
        }

        List<TrainingSession> sessions = daySchedule.get(timeOfDay);
        return sessions != null ? sessions : Collections.emptyList();
    }

    public List<CounterOfTrainings> getCountByCoaches() {
        List<CounterOfTrainings> counters = new ArrayList<>();
        for (Map.Entry<Coach, Integer> entry : coachTrainingCount.entrySet()) {
            counters.add(new CounterOfTrainings(entry.getKey(), entry.getValue()));
        }
        counters.sort(Comparator.comparingInt(CounterOfTrainings::getCount).reversed());
        return counters;
    }

    // Метод для удаления тренировки
    public void removeTrainingSession(TrainingSession session) {
        DayOfWeek day = session.getDayOfWeek();
        TimeOfDay time = session.getTimeOfDay();

        TreeMap<TimeOfDay, List<TrainingSession>> daySchedule = timetable.get(day);
        if (daySchedule != null && daySchedule.containsKey(time)) {
            List<TrainingSession> sessions = daySchedule.get(time);
            if (sessions.remove(session)) {
                // Обновляем счётчик тренера
                Coach coach = session.getCoach();
                int currentCount = coachTrainingCount.get(coach);
                if (currentCount == 1) {
                    coachTrainingCount.remove(coach);
                } else {
                    coachTrainingCount.put(coach, currentCount - 1);
                }
            }
        }
    }
}
