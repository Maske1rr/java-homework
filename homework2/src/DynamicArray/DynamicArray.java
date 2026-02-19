package DynamicArray;

public class DynamicArray{
    private int[] data;
    private int size;

    public DynamicArray(){
        this(10);
    }
    public DynamicArray(int initialCapacity){
        if (initialCapacity < 1){
            initialCapacity = 10;
        }
        data = new int[initialCapacity];
        size = 0;
    }
    private void ensureCapacity(int required){
        if (required <= data.length){
            return;
        }
        int doubled = data.length * 2;
        int newCap;
        if (doubled > required){
            newCap = doubled;
        }
        else{
            newCap = required;
        }
        int[] nd = new int[newCap];
        System.arraycopy(data, 0, nd, 0, size);
        data = nd;
    }
    public int size(){
        return size;
    }
    public boolean isEmpty(){
        return size == 0;
    }
    public boolean contains(int element){
        for (int i = 0; i < size; i++){
            if (data[i] == element){
                return true;
            }
        }
        return false;
    }
    public boolean add(int e){
        ensureCapacity(size + 1);
        data[size] = e;
        size = size + 1;
        return true;
    }
    public boolean containsAll(DynamicArray c){
        if (c == null){
            return false;
        }
        int cSize = c.size();
        for (int i = 0; i < cSize; i++){
            int v = c.get(i);
            if (!contains(v)){
                return false;
            }
        }
        return true;
    }
    public boolean addAll(DynamicArray c){
        if (c == null || c.size() == 0){
            return false;
        }
        int cSize = c.size();
        ensureCapacity(size + cSize);
        for (int i = 0; i < cSize; i++){
            data[size] = c.get(i);
            size = size + 1;
        }
        return true;
    }
    public boolean addAll(int index, DynamicArray c){
        if (index < 0 || index > size){
            throw new IndexOutOfBoundsException();
        }
        if (c == null || c.size() == 0){
            return false;
        }
        int cSize = c.size();
        ensureCapacity(size + cSize);
        System.arraycopy(data, index, data, index + cSize, size - index);
        for (int i = 0; i < cSize; i++){
            data[index + i] = c.get(i);
        }
        size = size + cSize;
        return true;
    }
    public boolean removeAll(DynamicArray c){
        if (c == null || c.size() == 0){
            return false;
        }
        boolean changed = false;
        for (int i = 0; i < size; ){
            if (c.contains(data[i])){
                remove(i);
                changed = true;
            }
            else{
                i++;
            }
        }
        return changed;
    }
    public boolean retainAll(DynamicArray c){
        if (c == null){
            clear();
            return true;
        }
        boolean changed = false;
        for (int i = 0; i < size; ){
            if (!c.contains(data[i])){
                remove(i);
                changed = true;
            }
            else{
                i++;
            }
        }
        return changed;
    }
    public void sort(){
        java.util.Arrays.sort(data, 0, size);
    }
    public void clear(){
        size = 0;
        data = new int[10];
    }
    public int get(int index){
        if (index < 0 || index >= size){
            throw new IndexOutOfBoundsException();
        }
        return data[index];
    }
    public int set(int index, int element){
        if (index < 0 || index >= size){
            throw new IndexOutOfBoundsException();
        }
        int old = data[index];
        data[index] = element;
        return old;
    }
    public void add(int index, int element){
        if (index < 0 || index > size){
            throw new IndexOutOfBoundsException();
        }
        ensureCapacity(size + 1);
        System.arraycopy(data, index, data, index + 1, size - index);
        data[index] = element;
        size = size + 1;
    }
    public long remove(int index){
        if (index < 0 || index >= size){
            throw new IndexOutOfBoundsException();
        }
        int old = data[index];
        int move = size - index - 1;
        if (move > 0){
            System.arraycopy(data, index + 1, data, index, move);
        }
        size = size - 1;
        return old;
    }
    public int indexOf(int element){
        for (int i = 0; i < size; i++){
            if (data[i] == element){
                return i;
            }
        }
        return -1;
    }
    public int lastIndexOf(int element){
        for (int i = size - 1; i >= 0; i--){
            if (data[i] == element){
                return i;
            }
        }
        return -1;
    }

}