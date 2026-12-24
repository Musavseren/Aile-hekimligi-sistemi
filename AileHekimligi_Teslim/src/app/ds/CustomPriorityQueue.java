package app.ds;
public class CustomPriorityQueue<T extends Comparable<T>>{
 private Object[] h=new Object[16];private int size;
 public void add(T v){if(size==h.length)grow();int i=size++;while(i>0){int p=(i-1)/2;T x=at(p);if(x.compareTo(v)<=0)break;h[i]=h[p];i=p;}h[i]=v;}
 public T peek(){return size==0?null:at(0);}public T poll(){if(size==0)return null;T result=at(0),last=at(--size);h[size]=null;if(size>0){int i=0;while(true){int l=i*2+1,r=l+1;if(l>=size)break;int c=(r<size&&at(r).compareTo(at(l))<0)?r:l;if(last.compareTo(at(c))<=0)break;h[i]=h[c];i=c;}h[i]=last;}return result;}
 public boolean isEmpty(){return size==0;}@SuppressWarnings("unchecked")private T at(int i){return(T)h[i];}private void grow(){Object[]n=new Object[h.length*2];System.arraycopy(h,0,n,0,size);h=n;}

    // Kopyadan okuyarak gerçek takip sırasını ve eşitliklerdeki sırayı koru.
    public void forEachOrdered(java.util.function.Consumer<T> visitor) {
        CustomPriorityQueue<T> copy = new CustomPriorityQueue<>();
        copy.h = h.clone();
        copy.size = size;
        while (!copy.isEmpty()) visitor.accept(copy.poll());
    }
}
