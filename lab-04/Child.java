public class Child extends Parent implements Describable{
    public Child(){
        super(7);
        IO.println("Child()");
    }
    @Override 
    public String label(){
        return "Child";
    }
    public String describe(){
        return "a Child object";
    }
}