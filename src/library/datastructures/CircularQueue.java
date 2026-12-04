package library.datastructures;
public class CircularQueue<T>{
    private T array[];
    private int front;
    private int rear = -1;
    private int capacity;
    private int size;

    @SuppressWarnings("unchecked")
    public CircularQueue(){
        this.capacity = 10;
        array = (T[]) new Object[capacity];
        this.size = 0;
        this.front = 0;
    }

    public boolean isEmpty(){
        return size == 0;
    }

    public boolean isFull(){
        return size == capacity;
    }

    // Adds an element at the next rear position, wrapping around with modulo arithmetic.
    public void enqueue(T data){
        if(data == null){
            throw new IllegalArgumentException("Null elements are not allowed!");
        }
        if(isFull()){
            resize();
        }
        rear = (rear+1)%capacity;
        array[rear] = data;
        size++;
    }

    @SuppressWarnings("unchecked")
    // Copies queue elements in logical FIFO order into a larger array, resetting the indexes.
    private void resize(){
        int newcapacity = capacity*2;
        T[] newarray = (T[]) new Object[newcapacity];
        for(int i=0; i<size; i++){
            newarray[i] = array[(front+i)%capacity];
        }
        array = newarray;
        capacity = newcapacity;
        front = 0;
        rear = size - 1;
    }

    // Removes and returns the front element, then advances the front index circularly.
    public T dequeue(){
        if(isEmpty()){
            throw new IllegalStateException("Queue is empty");
        }

        T value = array[front];
        array[front] = null;
        front = (front+1)%capacity;
        size--;
        return value;
    }

    public T peek(){
        if(isEmpty()){
            throw new IllegalStateException("Queue is empty");
        }
        return array[front];
    }

    public int size(){
        return size;
    }

    public int capacity(){
        return capacity;
    }

    public void clear(){
        while(!isEmpty()){
            dequeue();
        }
    }

    public void display(){
        if(isEmpty()){
            System.out.println("Queue is empty!");
            return;
        }
        for(int i=0; i<size; i++){
            System.out.print(array[(front+i)%capacity] + " ");
        }
        System.out.println();
    }
}
