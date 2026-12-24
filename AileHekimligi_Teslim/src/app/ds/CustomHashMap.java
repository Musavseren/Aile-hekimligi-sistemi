package app.ds;
public class CustomHashMap<K,V>{
 private static class E<K,V>{K k;V v;E<K,V> n;E(K k,V v){this.k=k;this.v=v;}}
 private final E<K,V>[] b;
 @SuppressWarnings("unchecked") public CustomHashMap(){b=(E<K,V>[])new E[101];}
 private int ix(K k){return (k.hashCode()&0x7fffffff)%b.length;}
 public void put(K k,V v){int i=ix(k);for(E<K,V> e=b[i];e!=null;e=e.n)if(e.k.equals(k)){e.v=v;return;}E<K,V> e=new E<>(k,v);e.n=b[i];b[i]=e;}
 public V get(K k){for(E<K,V> e=b[ix(k)];e!=null;e=e.n)if(e.k.equals(k))return e.v;return null;}
 public boolean remove(K k){int i=ix(k);E<K,V> p=null,c=b[i];while(c!=null){if(c.k.equals(k)){if(p==null)b[i]=c.n;else p.n=c.n;return true;}p=c;c=c.n;}return false;}

    public void forEachValue(java.util.function.Consumer<V> visitor) {
        for (E<K,V> head : b)
            for (E<K,V> item = head; item != null; item = item.n)
                visitor.accept(item.v);
    }
}
