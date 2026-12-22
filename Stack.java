public class Stack <E> 
{    
    private LinkedList <E> list;  
  
    public Stack() 
    {list = new LinkedList<E>() ;} 
       
    public void push(E data) 
    {list.insertAtFront(data);}        

    public E pop() 
    {return list.removeFromFront();}        

    public E peek() 
    {return list.getFirst();}        
    
    public boolean isEmpty()    
    {return list.isEmpty();}
}