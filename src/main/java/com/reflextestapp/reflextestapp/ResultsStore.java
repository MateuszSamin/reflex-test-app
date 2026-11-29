package com.reflextestapp.reflextestapp;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

class ResultsStore {
    private static final Path FILE = Path.of("driverreflex-results.properties");

    static Properties load() {
        Properties results = new Properties();
        try (Reader reader = Files.newBufferedReader(FILE)) {
            results.load(reader);
        } catch (IOException exception) {
        }
        return results;
    }

    static boolean save(MenuController.TestsList type, double average, double best, int errors,
                        List<Double> times) {
        Properties results = load();
        String key = type.name();
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

        String timesText = "";
        for (double time : times) {
            if (!timesText.isEmpty()) {
                timesText += ",";
            }
            timesText += Math.round(time);
        }

        results.setProperty(key + ".date", date);
        results.setProperty(key + ".average", String.valueOf(Math.round(average)));
        results.setProperty(key + ".best", String.valueOf(Math.round(best)));
        results.setProperty(key + ".errors", String.valueOf(errors));
        results.setProperty(key + ".times", timesText);

        try (Writer writer = Files.newBufferedWriter(FILE)) {
            results.store(writer, "Wyniki DriverReflex");
            return true;
        } catch (IOException exception) {
            exception.printStackTrace();
            return false;
        }
    }

    static List<Integer> loadTimes(Properties results, MenuController.TestsList type) {
        List<Integer> times = new ArrayList<>();
        String timesText = results.getProperty(type.name() + ".times");
        if (timesText == null || timesText.isEmpty()) {
            return times;
        }
        for (String time : timesText.split(",")) {
            times.add(Integer.parseInt(time));
        }
        return times;
    }
}