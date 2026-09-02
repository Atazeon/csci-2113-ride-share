public class Dispatch {

    static String[]  names     = {"Ada", "Grace", "Linus", "Ken", "Barbara", "Alan"};
    static int[]     zones     = {  3,      1,       4,      1,       2,        4  };
    static boolean[] available = { true,  false,   true,   true,   false,     true };
    static double[]  ratings   = { 4.8,    5.0,     4.1,    4.6,    4.9,      4.4  };

    // distance[a][b] = minutes to travel from zone a to zone b. Zones are 0-4.
    static int[][] distance = {
        { 0,  5,  9, 12, 14},
        { 5,  0,  6,  8, 11},
        { 9,  6,  0,  4,  7},
        {12,  8,  4,  0,  5},
        {14, 11,  7,  5,  0}
    };

    public static void main(String[] args) {
        printBoard();
        System.out.println("Available drivers: " + countAvailable());
        System.out.println("Average rating: " + averageRating());
        System.out.println("Best available driver: " + bestRatedAvailable());
        System.out.println("Nearest available driver: " + nearestAvailable(2));
    }

    //print one line per driver, showing name, zone, rating, and whether they are available separated by " | " String. Print available and unavailable drivers in the same pass. Ensure that each name is printed left justified and has the width of the longest name in the name array.
    
    static void printBoard(){
        int longestName = 0;
        for(String i : names){
            if(i.length() > longestName){
                longestName = i.length();
            }
        }
        for(int i = 0; i < names.length; i++){
            String a = "";
            if(available[i]){
                a = "AVAILABLE";
            }
            else{
                a = "UNAVAILABLE";
            }
            System.out.printf("%-" + longestName + "s | zone %d | %.1f | %s%n", names[i], zones[i], ratings[i], a);
        }
    }

    //return the number of available drivers

    static int countAvailable(){
        int count = 0;
        for(boolean i : available){
            if(i == true){
                count++;
            }
        }
        return count;
    }

    //return the average rating across all drivers, as a double

    static double averageRating(){
        double rating =0;
        for(double i : ratings){
            rating += i;
        }
        return rating/ratings.length;
    }

    //return the rating of the named driver, or -1.0 if no driver has that name

    static double ratingOf(String driverName){
        for(int i = 0; i < names.length; i++){
            if(names[i].equals(driverName)){
                return ratings[i];
            }
        }
        return -1.0;
    }

    //return the name of the available driver with the highest rating

    static String bestRatedAvailable(){
    int bestIndex = -1;
    for(int i = 0; i < ratings.length; i++){
        if(available[i] && (bestIndex == -1 || ratings[i] > ratings[bestIndex])){
            bestIndex = i;
        }
    }
    return bestIndex == -1 ? "NO DRIVER AVAILABLE" : names[bestIndex];
    }

    //return the name of the available driver with the smallest distance between riderZone and driver’s zone.
    //If two available drivers are equally close, return the one with the higher rating.
    //If nobody is available, return "NO DRIVER AVAILABLE"

    static String nearestAvailable(int riderZone){
    int minDist = Integer.MAX_VALUE;
    String driverName = "";
    double bestRating = 0.0;
    boolean ava = false;

    for(int i = 0; i < names.length; i++){
        if(available[i]){
            ava = true;
            int d = distance[zones[i]][riderZone];
            if(d < minDist){
                minDist = d;
                driverName = names[i];
                bestRating = ratings[i];
            } else if(d == minDist && ratings[i] > bestRating){
                driverName = names[i];
                bestRating = ratings[i];
            }
        }
    }

    if(ava){
        return driverName;
    }
    return "NO DRIVER AVAILABLE";
    }
}