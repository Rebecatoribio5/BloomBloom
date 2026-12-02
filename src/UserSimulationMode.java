import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAdjusters;


public class UserSimulationMode {
    private DayOfWeek selectedDay;
    private LocalTime simulatedTime;

    // constructor has a garden parameter that receives garden object as an argument from main
    // receives the existing Garden object garden from Main so the simulation can access the flowers
    public UserSimulationMode(Garden garden) {

        // gets and stores ONLY current date in "today" EXCLUDES time
        LocalDate today = RaleighTimeZone.getRaleighTime().toLocalDate();

        // finds monday of the current week to use as a starting date for calculating
        LocalDate startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));


    }
}