package com.aula.classe;

import com.aula.hash.*;
import java.util.Objects;

public class CriaHash<T> {
    private static final double MAX_LOAD = 0.75; // Aumentei levemente para facilitar alguns exercicios de teste
    private HashTableEntry<T>[] table;
    private int size = 0;

    private final IntKeyExtractor<T> keyExtractor;
    private final HashFunction hashFunction;

    @SuppressWarnings("unchecked")
    public CriaHash(IntKeyExtractor<T> keyExtractor, HashFunction hashFunction, int capacity ){
        this.keyExtractor = Objects.requireNonNull(keyExtractor);
        this.hashFunction = (hashFunction != null) ? hashFunction : new ModHashFunction();
        if(capacity < 2) capacity = 2;
        this.table = (HashTableEntry<T>[]) new HashTableEntry[capacity];
        for (int i=0;i< table.length;i++)
            table[i] = new HashTableEntry<>();
    }

    public CriaHash(IntKeyExtractor<T> keyExtractor, int capacity){
        this(keyExtractor, new ModHashFunction(), capacity);
    }

    public T buscarSemColisao(int chave) {
        int id = baseIndex(chave);
        if(table[id].state == State.OCCUPIED && table[id].key == id){
            return table[id].value;
        }
        return null;
    }

    // Método modificado para retornar a posição para o exercício 1
    public int inserirSemColisao(T info) {
        int id = keyExtractor.getKey(info);
        // ensureCapacity(); // Desativado para fins didáticos de testes de colisão simples
        int index = baseIndex(id);

        if(table[index].state != State.OCCUPIED){
            size++;
        } else {
            System.out.println("  [Colisão/Substituição] Posição " + index + " já ocupada pelo ID " + table[index].key);
        }
        table[index].key = id;
        table[index].value = info;
        table[index].state = State.OCCUPIED;
        return index;
    }

    public T buscarEnderecoAberto(int id) {
        int index = findSlotForSearch(id);
        return (index >=0) ? table[index].value : null;
    }

    public void inserirEnderecoAberto(T info) {
        int id = keyExtractor.getKey(info);
        ensureCapacity();
        int index = findSlotForInsert(id);
        if(index < 0) {
            rehash(table.length * 2);
            index = findSlotForInsert(id);
        }
        if(table[index].state != State.OCCUPIED){
            size++;
        }
        table[index].key = id;
        table[index].value = info;
        table[index].state = State.OCCUPIED;
        System.out.println("Inserido: " + info + " no índice [" + index + "]");
    }

    public int size(){ return size; }
    public int capacity(){ return table.length; }
    public double loadFactory(){ return (double) size() / capacity(); }

    private int baseIndex(int chave) {
        return hashFunction.hash(chave, capacity());
    }

    public void ensureCapacity(){
        if(loadFactory() > MAX_LOAD) rehash(capacity()*2);
    }

    @SuppressWarnings("unchecked")
    private void rehash(int newCapacity) {
        System.out.println("--- Redimensionando tabela de " + capacity() + " para " + newCapacity + " ---");
        HashTableEntry<T>[] old = table;
        table = (HashTableEntry<T>[]) new HashTableEntry[newCapacity];
        for(int i=0; i<capacity(); i++) table[i] = new HashTableEntry<>();
        size = 0;
        for(HashTableEntry<T> e : old){
            if(e.state == State.OCCUPIED){
                inserirEnderecoAberto(e.value);
            }
        }
    }

    private int sondagemLinear(int h, int i, int cap){ return (h+i) % cap; }

    private int findSlotForInsert(int id) {
        int cap = capacity();
        int h = baseIndex(id);
        int firstDeleted = -1;
        for(int i=0;i<cap;i++){
            int index = sondagemLinear(h, i, cap);
            State state = table[index].state;
            if(state == State.EMPTY){
                return (firstDeleted >=0) ? firstDeleted : index;
            } else if (state == State.DELETED) {
                if(firstDeleted < 0) firstDeleted = index;
            } else {
                if(table[index].key == id) return index;
            }
        }
        return -1;
    }

    private int findSlotForSearch(int key){
        int cap = capacity();
        int h = baseIndex(key);
        for(int i=0;i<cap;i++){
            int index = sondagemLinear(h,i,cap);
            State state = table[index].state;
            if(state == State.EMPTY) return -1;
            if(state == State.OCCUPIED && table[index].key == key) return index;
        }
        return -1;
    }

    // Método auxiliar para imprimir a tabela (para os exercícios)
    public void printTabela() {
        System.out.print("[ ");
        for(int i=0; i<capacity(); i++) {
            if (table[i].state == State.OCCUPIED)
                System.out.print(i + ":{" + table[i].value + "} ");
            else
                System.out.print(i + ":{_} ");
        }
        System.out.println("]");
    }
}