package app.ds;
public class CustomLinkedList<T>{
 private static class N<T>{T v;N<T> n;N(T v){this.v=v;}} private N<T> h,t;private int size;
 public void add(T v){N<T> x=new N<>(v);if(h==null)h=t=x;else{t.n=x;t=x;}size++;}
 public int size(){return size;} public T get(int i){if(i<0||i>=size)throw new IndexOutOfBoundsException();N<T>x=h;for(int j=0;j<i;j++)x=x.n;return x.v;}
 public String toDisplayString(){StringBuilder s=new StringBuilder();for(N<T>x=h;x!=null;x=x.n)s.append(x.v).append("\n");return s.toString();}

    public void forEach(java.util.function.Consumer<T> visitor) {
        for (N<T> node = h; node != null; node = node.n)
            visitor.accept(node.v);
    }
}
