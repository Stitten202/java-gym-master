package ru.yandex.practicum.gym;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.DayOfWeek;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TimetableTest {
    private Timetable timetable;
    private Group adultGroup;
    private Coach coach;
    private TrainingSession session1;
    private TrainingSession session2;

    @BeforeEach
    void setUp() {
        timetable = new Timetable();
        adultGroup = new Group("Adult Fitness", Age.ADULT, 60);
        coach = new Coach("Иванов", "Иван", "Иванович");
        session1 = new TrainingSession(adultGroup, coach, DayOfWeek.MONDAY, new TimeOfDay(10, 0));
        session2 = new TrainingSession(adultGroup, coach, DayOfWeek.MONDAY, new TimeOfDay(11, 0));
    }

    @Test
    void testAddNewTrainingSession_Success() {
        assertDoesNotThrow(() -> timetable.addNewTrainingSession(session1));
        assertEquals(1, timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY).size());
    }

    @Test
    void testAddDuplicateTrainingSession_ThrowsException() {
        timetable.addNewTrainingSession(session1);
        assertThrows(IllegalArgumentException.class,
                () -> timetable.addNewTrainingSession(session1));
    }

    @Test
    void testOverlappingTrainingSession_ThrowsException() {
        // Тренировка с длительностью 60 минут перекрывается с 10:30 до 11:30
        TrainingSession overlapping = new TrainingSession(
                adultGroup, coach, DayOfWeek.MONDAY, new TimeOfDay(10, 30));

        timetable.addNewTrainingSession(session1);
        assertThrows(IllegalArgumentException.class,
                () -> timetable.addNewTrainingSession(overlapping));
    }

    @Test
    void testGetTrainingSessionsForDay_EmptyDay() {
        assertTrue(timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY).isEmpty());
    }

    @Test
    void testGetCountByCoaches_Sorted() {
        TrainingSession session3 = new TrainingSession(
                adultGroup, new Coach("Петров", "Пётр", "Петрович"),
                DayOfWeek.MONDAY, new TimeOfDay(12, 0));

        timetable.addNewTrainingSession(session1);
        timetable.addNewTrainingSession(session2);
        timetable.addNewTrainingSession(session3);

        List<CounterOfTrainings> counts = timetable.getCountByCoaches();
        assertEquals("Иванов Иван Иванович: 2 тренировок", counts.get(0).toString());
        assertEquals("Петров Пётр Петрович: 1 тренировок", counts.get(1).toString());
    }
}
