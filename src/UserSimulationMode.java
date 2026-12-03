import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;



public class UserSimulationMode {

    //stores selected user weekday, set to monday by default
    private DayOfWeek selectedDay = DayOfWeek.MONDAY;

    // stores chosen user time, set to 12:00PM by default

    private LocalTime simulatedTime = LocalTime.NOON;
    private Garden garden;
    private LocalDate startOfWeek;

    // constructor has a garden parameter that receives garden object as an argument from main
    // receives the existing Garden object garden from Main so the simulation can access the flowers
    public UserSimulationMode(Garden garden) {
        this.garden = garden;

        // gets and stores ONLY current date in "today" EXCLUDES time
        LocalDate today = RaleighTimeZone.getRaleighTime().toLocalDate();

        // finds monday of the current week to use as a starting date for calculating
        startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

    }
    // updates the selected week day with the day the user chooses within the GUI
    // this allows getSelectedDate() to calculate the corresponding calendar date
    public void setSelectedDay (DayOfWeek selectedDay) {
        this.selectedDay = selectedDay;

    }

    // updates the simulated time based on what timer the user selects within the GUI
    public void setSimulatedTime(LocalTime simulatedTime) {
        this.simulatedTime = simulatedTime;
    }

    public LocalTime getSimulatedTime() {
        return simulatedTime;
    }

    public LocalDate getSelectedDate() {
        return startOfWeek.plusDays(selectedDay.getValue() -1);
    }
}