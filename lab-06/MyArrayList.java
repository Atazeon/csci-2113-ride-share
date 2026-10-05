public class MyArrayList<E> implements Cloneable {
    private static final int INITIAL_CAPACITY = 100;
    private E[] list;
    private int size = 0;

    @SuppressWarnings("unchecked")
    public MyArrayList(){
        list = (E[]) new Object[INITIAL_CAPACITY];
    }

    public int size(){return size;}
    public boolean isEmpty(){return size == 0;}

    public void add(E element){ add(size, element);}
    public void add(int index, E element){
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException(index);
        }
        if(size == list.length){
            grow();
        }
        for(int i = size; i > index; i--){
            list[i] = list[i-1];
        }
        list[index] = element;
        size++;
    }
    public E get(int index){
        checkIndex(index);
        return list[index];
    }
    private void checkIndex(int index) {
    if (index < 0 || index >= size) {
        throw new IndexOutOfBoundsException(index);
    }
    }   
    public E set(int index, E element){
        checkIndex(index);
        E oldValue = list[index];
        list[index] = element;
        return oldValue;
    }
    @SuppressWarnings("unchecked")
    private void grow(){
        int newCapacity = list.length * 2;
        E[] newList = (E[]) new Object[newCapacity];
        for(int i = 0; i < size; i++){
            newList[i] = list[i];
        }
        list = newList;
    }
    public E remove(int index){
        checkIndex(index);
        E removedValue = list[index];
        for(int i = index; i < size - 1; i++){
            list[i] = list[i+1];
        }
        size--;
        list[size] = null;
        return removedValue;
    }

    public void addAll(MyArrayList<? extends E> other) {
        int count = other.size();
        for (int i = 0; i < count; i++) {
            add(other.get(i));
        }
    }

    @Override
    public MyArrayList<E> clone() throws CloneNotSupportedException {
        @SuppressWarnings("unchecked")
        MyArrayList<E> copy = (MyArrayList<E>) super.clone();
        copy.list = list.clone();
        return copy;
    }
}
