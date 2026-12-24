package app.ds;
public class CustomQueue<T>{private static class N<T>{T v;N<T> n;N(T v){this.v=v;}}private N<T> f,r;public void enqueue(T v){N<T>x=new N<>(v);if(r==null)f=r=x;else{r.n=x;r=x;}}public T dequeue(){if(f==null)return null;T v=f.v;f=f.n;if(f==null)r=null;return v;}public boolean isEmpty(){return f==null;}}
