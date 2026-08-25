package uz.java.tenzorsoft.subscribe_master;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Random;

public class Main {
    public static void main(String[] args) {

        /*LocalDate targetDate = LocalDate.now().plusDays(2);
        LocalDateTime start = targetDate.atStartOfDay();
        LocalDateTime end = targetDate.atTime(LocalTime.MAX);

        System.out.println("start: " + start);
        System.out.println("end: " + end);*/

        Random rand = new Random();
        Double v = rand.nextDouble(12000, 13000);
        int i = v.intValue();
        System.out.println("i = " + i);

    }
}
