package ru.yandex.practicum.gym;

public class Group {
    private final String title;
    private final Age age;
    private final int duration;

    public Group(String title, Age age, int duration) {
        this.title = title;
        this.age = age;
        if (duration <= 0) {
            throw new IllegalArgumentException("Длительность должна быть положительной");
        }
        this.duration = duration;
    }


    public String getTitle() {
        return title;
    }

    public Age getAge() {
        return age;
    }

    public int getDuration() {
        return duration;
    }
}

