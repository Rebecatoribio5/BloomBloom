import java.time.DayOfWeek;



void main() {
    // EVERYTHING CURRENTLY UNDER THIS IS TESTING ONLY!!
    //"images/..." gives the location of the image as a text
    Flower tulip = new Flower("Tulip", "images/tulip_closed.png",
            "images/tulip_partial.png", "images/tulip_open.png");


    Flower daisy = new Flower("Daisy", "images/daisy_closed.png",
            "images/daisy_partial.png", "images/daisy_open.png");


    Flower hibiscus = new Flower ("Hibiscus", "images/hibiscus_closed.png",
            "images/hibiscus_partial.png", "images/hibiscus_open.png");


    Flower carnation = new Flower ("Carnation", "images/carnation_closed.png",
            "images/carnation_partial.png", "images/carnation_open.png");

    Flower poppy = new Flower ("Poppy", "images/poppy_closed.png",
            "images/poppy_partial.png", "images/poppy_open.png");



    Garden garden = new Garden();
    garden.addFlower(tulip);
    garden.addFlower(daisy);
    garden.addFlower(hibiscus);
    garden.addFlower(carnation);
    garden.addFlower(poppy);

   
    GardenGUI gui = new GardenGUI(garden); //passing existing argument to constructor in GardenGUI
}
