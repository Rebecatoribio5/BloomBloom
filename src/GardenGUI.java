//class for the graphical user interface/GUI

/*swing provides the tools we'll to create the application window (JFrame),
display text (JLabel), and organize the layout (JPanel).*/

/*organization for dummies: create window > create panel > create labels >
add labels to panel > finally, attach the panel to the window*/


import javax.swing.*; // "*" imports all accessible classes in javax.swing including BoxLayout
import java.io.IOException;
import java.time.DayOfWeek;
import java.awt.Image; //image is class in awt with methods for image quality/size
// imported individually to see what specific classes are being utilized
import java.time.LocalDate;
import java.time.format.DateTimeFormatter; // allows time to be displayed without nanoseconds
import java.time.LocalTime;
import java.util.Hashtable;

public class GardenGUI {
    private JFrame frame;
    private JLabel label;
    private JPanel panel;

   //separate label to independently display day from flower name
    private JLabel dayLabel;
    private JLabel timeLabel;
    private JLabel imageLabel;

    //so GUI can access the garden/flowers even after constructor done running
    private Garden garden;

    // stores the UserSimulationMode objects so the GUI can access and control the simulation
    private UserSimulationMode simulationMode;

    // tracks if the GUI is currently displaying simulation mode.
    private boolean simulationActive = false;

    // button that allows the user to switch between real-time and simulation modes.
    private JButton modeButton;

    // dropdown menu that lets the user select a weekday for simulation.
    private JComboBox<DayOfWeek> daySelector;

    // slider that lets the user choose a simulated time of day.
    private JSlider timeSlider;

    // timer that updates the flower using actual Raleigh time.
    private Timer timer;

    // timer that updates the displayed clock every second.
    private Timer clockTimer;

    //creates a new application window that displays Bloom Bloom at top
    public GardenGUI(Garden garden) {
        this.garden = garden;

        // creates the simulation object using the same garden object as the GUI
        try {
            simulationMode = new UserSimulationMode(garden);
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return;
        }

        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("h:mm:ss a");
        frame = new JFrame("Bloom Bloom"); //only window title

        DayOfWeek today = RaleighTimeZone.getRaleighTime().getDayOfWeek();



        /* accesses created time zone class, then retrieves the current date+time,
        after it figures out what exact weekday
         */



        frame.setSize(500, 500);
        // frame doesn't fully close when "X" is clicked. must tell java to close application.
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        //area inside window where objects such as flower image can be held
        panel = new JPanel();

        // creates the button used to switch to simulation mode.
        modeButton = new JButton("Simulation Mode");

        modeButton.setAlignmentX(JButton.CENTER_ALIGNMENT);

        // creates a dropdown containing weekdays Monday through Friday.
        daySelector = new JComboBox<>(new DayOfWeek[]{
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY
        });

        // creates a time slider ranging from midnight to 11:59 PM, starting at noon.
        // 0 = minimum value(midnight) , 1439 = max value(11:59pm), 720 = starting value (afternoon)
        timeSlider = new JSlider(0, 1439, 720);

        // disables the simulation controls until simulation mode is activated.
        daySelector.setEnabled(false);
        timeSlider.setEnabled(false);

        // displays tick marks at six-hour intervals.
        timeSlider.setMajorTickSpacing(360);
        timeSlider.setPaintTicks(true);
        timeSlider.setPaintLabels(true);

        Hashtable<Integer, JLabel> labels = new Hashtable<>();
        labels.put(0, new JLabel("12 AM"));
        labels.put(360, new JLabel("6 AM"));
        labels.put(720, new JLabel("12 PM"));
        labels.put(1080, new JLabel("6 PM"));
        labels.put(1439, new JLabel("11:59 PM"));
        timeSlider.setLabelTable(labels);


        // updates the simulation when the user selects a different weekday.
        daySelector.addActionListener(e -> {
            DayOfWeek selectedDay = (DayOfWeek) daySelector.getSelectedItem();

            try {
                simulationMode.setSelectedDay(selectedDay);

                // updates the selected flower's stage using the simulated time.
                Flower selectedFlower = simulationMode.updateSelectedFlowerStage();

                // updates the displayed weekday.
                dayLabel.setText(selectedDay.toString());

                // checks whether a flower exists for the selected weekday.
                if (selectedFlower != null) {

                    // Updates the displayed flower name.
                    label.setText(selectedFlower.getName());

                    // Displays the selected flower's current image.
                    updateFlowerImage(selectedFlower);

                } else {
                    // Prevents the previous flower from remaining visible.
                    label.setText("No flower assigned.");
                    imageLabel.setIcon(null);
                }

            } catch (IOException | InterruptedException ex) {
                ex.printStackTrace();
            }
        });

        // updates the simulated garden when the user moves the time slider.
        timeSlider.addChangeListener(e -> {

            // retrieves the slider's selected value in minutes.
            int totalMinutes = timeSlider.getValue();

            // converts the slider's selected minutes into a LocalTime value.
            LocalTime selectedTime = LocalTime.of(totalMinutes / 60, totalMinutes % 60);


            // updates the simulated time stored in UserSimulationMode.
            simulationMode.setSimulatedTime(selectedTime);

            // updates the selected flower's stage using the new simulated time.
            Flower selectedFlower = simulationMode.updateSelectedFlowerStage();

            // updates the displayed clock to show the simulated time.
            timeLabel.setText(selectedTime.format(timeFormatter));
            if (selectedFlower != null) {
                // updates the displayed flower name.
                label.setText(selectedFlower.getName());

                // updates the displayed flower image.
                updateFlowerImage(selectedFlower);

            }
        });



        // changes the active mode when the button is clicked.
        // addActionListener() tells java what do to when button clicked
        modeButton.addActionListener(e -> {
            simulationActive = !simulationActive;

            if (simulationActive) {
                // updates the button to allow returning to real-time mode.
                modeButton.setText("Real-Time Mode");
                daySelector.setEnabled(true);
                timeSlider.setEnabled(true);

                // updates the displayed weekday to the selected simulation day.
                dayLabel.setText(simulationMode.getSelectedDate().getDayOfWeek().toString());

                // updates the displayed clock to the simulated time.
                timeLabel.setText(simulationMode.getSimulatedTime().format(timeFormatter));

                // retrieves and updates the selected flower's stage.
                Flower selectedFlower = simulationMode.updateSelectedFlowerStage();

                // displays the selected flower's name and image.
                if (selectedFlower != null) {
                    label.setText(selectedFlower.getName());
                    updateFlowerImage(selectedFlower);
                } else {
                    label.setText("No flower assigned.");
                    imageLabel.setIcon(null);
                }
                

                // stops the real-time flower updates.
                if (timer != null) {
                    timer.stop();
                }

                // stops the real-time clock updates.
                if (clockTimer != null) {
                    clockTimer.stop();
                }

            } else {
                // updates the button to allow entering simulation mode again.
                modeButton.setText("Simulation Mode");
                daySelector.setEnabled(false);
                timeSlider.setEnabled(false);

                // restores the garden using the actual Raleigh date and time.
                try {
                    showRealTimeGarden();
                } catch (IOException | InterruptedException ex) {
                    ex.printStackTrace();
                }

                // resumes real-time flower updates if the timer exists.
                if (timer != null) {
                    timer.start();
                }

                // resumes the real-time clock if the timer exists.
                if (clockTimer != null) {
                    clockTimer.start();
                }
            }
        });
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS)); /* setLayout() tells the panel which layout
                                                                  manager to use, boxlayout is a swing layout
                                                                  manager to arrange components in a single row/column,
                                                                  Y_AXIS to stack vertically.*/

        // creates an empty label that can display flower images in either mode.
        imageLabel = new JLabel();
        imageLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);

        Flower flower = garden.getFlowerForDay(today);//flower based off current day
        if (flower != null ) {
            LocalDate todayDate = RaleighTimeZone.getRaleighTime().toLocalDate(); // stores/gets just the date

            final SunriseSunset.SunTimes times;
            try {
                 // stores the current day's sunset/sunrise times
                 times = SunriseSunset.getTimes(todayDate);

                // updates flower by sun arguments
                 flower.updateFlowerStage(times.getSunrise(), times.getSunset());

               // catches potential API exceptions and prints error information
            }catch (IOException | InterruptedException e) {
                e.printStackTrace(); //prints details about the error
                return;
            }


            ImageIcon originalImage = new ImageIcon(flower.getCurrentImage()); /*keeping reference to OG image
                                                                                 before scaling */

            Image scaledImage = originalImage.getImage().getScaledInstance(350, 350, Image.SCALE_SMOOTH);                      /* Image represents actual image,
                                                                                  ImageIcon is Swing class for using
                                                                                  image in components like JLabel
                                                                                              */
            ImageIcon flowerImage = new ImageIcon(scaledImage); //JLabel displays the image through an ImageIcon
            

            label = new JLabel(flower.getName()); //text INSIDE the window
            label.setAlignmentX(JLabel.CENTER_ALIGNMENT);        /*sets alignment horizontally within
                                                                  vertical BoxLayout and centers it horizontally*/
            imageLabel.setIcon(flowerImage);





            /* timer to repeatedly executes the code while the program runs
           -first argument (60000): Sets the delay in milliseconds. 60,000 ms = 60 seconds,
           -second argument (e -> { }): A lambda expression that tells the timer what code to execute each time it fires
            */

            timer = new Timer(60000, e -> {
                // updated the flower's stage
                flower.updateFlowerStage(times.getSunrise(), times.getSunset());

                // load the image for the updated stage
                ImageIcon originalUpdatedImage = new ImageIcon(flower.getCurrentImage());

                // scale the image
                Image scaledUpdatedImage =
                        originalUpdatedImage.getImage().getScaledInstance(350, 350, Image.SCALE_SMOOTH);

                // wrapping resized image in an image icon
                ImageIcon updatedImage = new ImageIcon(scaledUpdatedImage); // JLabel expects Icon not Image

                // replaces the current image in imageLabel by using setIcon method
                imageLabel.setIcon(updatedImage);


            });
            timer.start();


        }else { //accounting for weekends/null
            label = new JLabel("The garden is resting. . .");
        }

        JPanel flowerPanel = new JPanel();

        flowerPanel.setLayout(new BoxLayout(flowerPanel, BoxLayout.Y_AXIS));

        //BoxLayout.Y_AXIS stacks components in order added, so add according to order: day,image,name
        dayLabel = new JLabel(today.toString());
        dayLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);

        timeLabel = new JLabel(RaleighTimeZone.getRaleighTime().toLocalTime().format(timeFormatter));
        timeLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);

        // updates the displayed clock every second, including on weekends.
        clockTimer = new Timer(1000, e -> {
            timeLabel.setText(RaleighTimeZone.getRaleighTime().format(timeFormatter));
        });

        clockTimer.start();

        panel.add(Box.createVerticalGlue());            // creates/fills empty space above

        panel.add(dayLabel);                          // weekday added to outer/main panel

        panel.add(timeLabel);

        panel.add(modeButton);

        panel.add(daySelector);

        panel.add(timeSlider);

        panel.add(Box.createVerticalGlue());//  creates empty space between weekday and flower name+image

        flowerPanel.add(imageLabel);
        flowerPanel.add(label);                   // flower name added to inner panel

        panel.add(flowerPanel);                 // adding inner flower panel to outer main panel

        panel.add(Box.createVerticalGlue());   // creates empty space below

        frame.add(panel);                      // add the main panel(including flower panel) to the window

        frame.setVisible(true);








    }

    // restores the garden display using the actual Raleigh date and time.
    private void showRealTimeGarden() throws IOException, InterruptedException {

        // retrieves the current Raleigh date and time.
        java.time.ZonedDateTime currentTime = RaleighTimeZone.getRaleighTime();

        // gets the actual weekday and date.
        DayOfWeek today = currentTime.getDayOfWeek();
        LocalDate todayDate = currentTime.toLocalDate();

        // updates the displayed weekday and clock.
        dayLabel.setText(today.toString());
        timeLabel.setText(currentTime.format(
                DateTimeFormatter.ofPattern("h:mm:ss a")));

        // retrieves the flower assigned to the actual weekday.
        Flower flower = garden.getFlowerForDay(today);

        if (flower != null) {

            // retrieves sunrise and sunset only when a flower exists.
            SunriseSunset.SunTimes times = SunriseSunset.getTimes(todayDate);

            // updates the flower stage using the actual Raleigh time.
            flower.updateFlowerStage(
                    currentTime.toLocalTime(),
                    times.getSunrise(),
                    times.getSunset());

            // restores the actual flower name and image.
            label.setText(flower.getName());
            updateFlowerImage(flower);

        } else {

            // displays the resting message on weekends.
            label.setText("The garden is resting. . .");
            imageLabel.setIcon(null);
        }
    }

    // updates the displayed flower image.
    private void updateFlowerImage(Flower flower) {

        // checks that a flower exists before trying to retrieve its image.
        if (flower != null) {

            // retrieves the image associated with the flower's current stage.
            ImageIcon originalImage = new ImageIcon(flower.getCurrentImage());

            // resizes the image to fit the GUI.
            Image scaledImage = originalImage.getImage().getScaledInstance(
                    350, 350, Image.SCALE_SMOOTH);

            // displays the resized image in the existing image label.
            imageLabel.setIcon(new ImageIcon(scaledImage));
        }
    }
}
