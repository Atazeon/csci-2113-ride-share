public class DispatchBoard {
    public static void main(String[] args){
        Driver a = new Driver("Grace", 1, false, 5.0);
        Driver b = new Driver("Grace", 1, false, 5.0);

        System.out.println(a == b);    
        System.out.println(a.equals(b)); 
    }
}