public class Main {
    public static void main(String[] args) {
        Driver driver = new Driver("Alex", 1, true, 4.5);
        Rider rider = new Rider("Sam", 4.0);
        Driver secondDriver = new Driver("Taylor", 2, true, 4.8,
                                         new Vehicle("LAB4"));
        System.out.println(driver.getId());
        System.out.println(rider.getId());
        System.out.println(secondDriver.getId());

        Describable[] things = new Describable[2];
        things[0] = new Child();
        things[1] = new Unrelated();
        for (int i = 0; i < things.length; i++) {
            IO.println(things[i].describe());
        }
    }
}
