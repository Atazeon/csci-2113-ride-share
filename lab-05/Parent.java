public abstract class Parent{
    public Parent(int x){
        IO.println("Parent(" + x +")");
    }
    public void greet(){
        IO.println("Parent.greet() from" + label());
    }
    public abstract String label();
}