import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.io.IOException;



public class UserSimulationMode {

    //stores selected user weekday, set to monday by default
    private DayOfWeek selectedDay = DayOfWeek.MONDAY;

    // stores chosen user time, set to 12:00PM by default

    private LocalTime simulatedTime = LocalTime.NOON;
    private Garden garden;
    private LocalDate startOfWeek;
    private LocalTime sunrise;
    private LocalTime sunset;

    // constructor has a garden parameter that receives garden object as an argument from main
    // receives the existing Garden object garden from Main so the simulation can access the flowers
    public UserSimulationMode(Garden garden) throws IOException, InterruptedException {
        this.garden = garden;

        // gets and stores ONLY current date in "today" EXCLUDES time
        LocalDate today = RaleighTimeZone.getRaleighTime().toLocalDate();

        // finds monday of the current week to use as a starting date for calculating
        startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        // loads the sunrise and sunset times for the intial weekday (Monday)
        loadSunriseSunset();

    }
    // updates the selected week day with the day the user chooses within the GUI
    // this allows getSelectedDate() to calculate the corresponding calendar date
    public void setSelectedDay (DayOfWeek selectedDay) throws IOException, InterruptedException {
        this.selectedDay = selectedDay;

        //loads the sunrise and sunset times according to the new/recent selected weekday
        loadSunriseSunset();

    }

    // updates the simulated time based on what timer the user selects within the GUI slider
    public void setSimulatedTime(LocalTime simulatedTime) {
        this.simulatedTime = simulatedTime;
    }

    public LocalTime getSimulatedTime() {
        return simulatedTime;
    }


    public LocalDate getSelectedDate() {
        return startOfWeek.plusDays(selectedDay.getValue() -1);

    }


    // retrieves the sunrise and sunset times for the user selected weekday's date
    public void loadSunriseSunset() throws IOException, InterruptedException {

        // asks for the sunrise and sunset times for the selected date
        SunriseSunset.SunTimes times =
                SunriseSunset.getTimes(getSelectedDate());

        // stores the retrieves sun set/rise times for future flower stage calculations
        sunrise = times.getSunrise();
        sunset = times.getSunset();
    }

    /* retrieves the flower for the selected weekday and updates its stage
     using the simulated time and the selected day's sunrise and sunset. */
    public Flower updateSelectedFlowerStage() {

        // Retrieves the flower assigned to the currently selected weekday.
        Flower selectedFlower = garden.getFlowerForDay(selectedDay);

        // Uses the overloaded method in Flower to calculate the stage
        // based on the user's simulated time instead of the actual Raleigh time.
        if (selectedFlower != null) {
            selectedFlower.updateFlowerStage(simulatedTime, sunrise, sunset);
        }

        // Returns the updated flower so the GUI can display its correct image.
        return selectedFlower;
    }


}