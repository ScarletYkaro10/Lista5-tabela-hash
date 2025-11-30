package com.aula;

import com.aula.classe.CriaHash;
import com.aula.hash.IntKeyExtractor;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

public class ExerciciosHash {

    static class ParteTraje {
        int id; double peso;
        public ParteTraje(int id, double peso) { this.id = id; this.peso = peso; }
        @Override public String toString() { return "Parte " + id + "(" + peso + "kg)"; }
    }

    static class Heroi {
        int codigo; String nome;
        public Heroi(int codigo, String nome) { this.codigo = codigo; this.nome = nome; }
        @Override public String toString() { return nome + "(" + codigo + ")"; }
    }

    public static void exercicio1() {
        System.out.println("\n=== 1. Lex Luthor (Traje) ===");
        IntKeyExtractor<ParteTraje> extractor = p -> p.id;
        CriaHash<ParteTraje> tabela = new CriaHash<>(extractor, 5);

        System.out.println("Inserindo 5 peças:");
        tabela.inserirSemColisao(new ParteTraje(1, 10.5));
        tabela.inserirSemColisao(new ParteTraje(5, 50.0));
        tabela.inserirSemColisao(new ParteTraje(12, 12.0));
        tabela.inserirSemColisao(new ParteTraje(8, 8.5));
        tabela.inserirSemColisao(new ParteTraje(4, 4.0));

        tabela.printTabela();
    }

    // 2. Batman (Colisões)
    public static void exercicio2() {
        System.out.println("\n=== 2. Batman (Acesso Batcaverna) ===");
        // Inserir 7, 12, 22, 32 em tabela tamanho 10.
        // 7 % 10 = 7
        // 12 % 10 = 2
        // 22 % 10 = 2 (Colisão!)
        // 32 % 10 = 2 (Colisão!)

        IntKeyExtractor<Heroi> ext = h -> h.codigo;
        CriaHash<Heroi> tabela = new CriaHash<>(ext, 10);

        // Usamos inserirEnderecoAberto para tratar a colisão (Sondagem Linear)
        tabela.inserirEnderecoAberto(new Heroi(7, "Batman"));
        tabela.inserirEnderecoAberto(new Heroi(12, "Robin"));
        tabela.inserirEnderecoAberto(new Heroi(22, "Nightwing")); // Vai colidir no 2, deve ir pro 3
        tabela.inserirEnderecoAberto(new Heroi(32, "Batgirl"));   // Vai colidir no 2 e 3, deve ir pro 4

        tabela.printTabela();
    }

    // 3. Flash (Contar Colisões)
    public static void exercicio3() {
        System.out.println("\n=== 3. Flash (Contagem de Colisões) ===");
        // Gerar 20 numeros, tabela tamanho 11.
        // ATENÇÃO: Se usarmos a classe CriaHash, ela vai redimensionar porque 20 > 11.
        // Para responder o exercício conforme a teoria (sem redimensionar), vamos simular aqui:

        int tamanho = 11;
        int[] tabelaSimulada = new int[tamanho]; // 0 = vazio, 1 = ocupado
        int colisoes = 0;
        Random random = new Random();

        System.out.print("Números gerados: ");
        for(int i=0; i<20; i++) {
            int num = random.nextInt(100);
            System.out.print(num + " ");

            int hash = num % tamanho;
            if (tabelaSimulada[hash] == 1) {
                colisoes++;
            } else {
                tabelaSimulada[hash] = 1;
            }
        }
        System.out.println("\nTotal de Colisões na tabela fixa de 11: " + colisoes);
    }

    // 4. Mulher-Maravilha (Hash ASCII)
    public static void exercicio4() {
        System.out.println("\n=== 4. Mulher-Maravilha (Iniciais ASCII) ===");
        // Função Hash: Soma ASCII % tamanho.

        // Adaptador: Transforma a String (Nome) na soma dos seus ASCIIs para usar no IntKeyExtractor
        IntKeyExtractor<String> asciiExtractor = nome -> {
            int soma = 0;
            for(char c : nome.toCharArray()) soma += c;
            return soma;
        };

        // Tamanho 7
        CriaHash<String> tabela = new CriaHash<>(asciiExtractor, 7);

        String[] inimigos = {"Ares", "Cheetah", "Circe"};

        for(String ini : inimigos) {
            int soma = asciiExtractor.getKey(ini);
            int indice = soma % 7;
            System.out.println("Inimigo: " + ini + " | Soma ASCII: " + soma + " | Índice (mod 7): " + indice);
            tabela.inserirSemColisao(ini);
        }
        tabela.printTabela();
    }

    // 5. Homem de Ferro (Inserção sem colisão - Falhas)
    public static void exercicio5() {
        System.out.println("\n=== 5. Homem de Ferro (Armaduras) ===");
        // Tabela tamanho 10. Inserir 8 itens. Usar 'inserirSemColisao' que falha/substitui se ocupado.

        IntKeyExtractor<Integer> ext = id -> id;
        CriaHash<Integer> tabela = new CriaHash<>(ext, 10);

        int[] armaduras = {10, 20, 30, 40, 15, 25, 35, 45};
        // 10, 20, 30, 40 -> Todos vão para o índice 0 (pois 10%10=0, 20%10=0...)
        // Isso vai gerar muita falha de substituição.

        for(int armadura : armaduras) {
            System.out.print("Tentando inserir " + armadura + ": ");
            tabela.inserirSemColisao(armadura);
        }
        tabela.printTabela();
    }

    // 6. Arqueiro Verde (Encadeamento Separado)
    public static void exercicio6() {
        System.out.println("\n=== 6. Arqueiro Verde (Encadeamento Separado) ===");
        // A classe do professor usa Endereçamento Aberto.
        // O exercício pede Encadeamento (Listas ligadas em cada posição).
        // Vamos simular aqui:

        int tamanho = 5;
        // Criando um array de Listas
        LinkedList<Integer>[] tabelaEncadeada = new LinkedList[tamanho];
        for(int i=0; i<tamanho; i++) tabelaEncadeada[i] = new LinkedList<>();

        int[] codigosFlechas = {10, 15, 20, 7, 3};
        // 10%5=0, 15%5=0, 20%5=0 (Colisões no 0)
        // 7%5=2
        // 3%5=3

        for(int codigo : codigosFlechas) {
            int indice = codigo % tamanho;
            tabelaEncadeada[indice].add(codigo);
            System.out.println("Flecha " + codigo + " adicionada na lista do índice " + indice);
        }

        System.out.println("Estado Final da Tabela Encadeada:");
        for(int i=0; i<tamanho; i++) {
            System.out.println("Índice " + i + ": " + tabelaEncadeada[i]);
        }
    }

    // 7. Superman (Cidades salvas)
    public static void exercicio7() {
        System.out.println("\n=== 7. Superman (Cidades) ===");
        // Tamanho 5, inserir 7 números.
        // Como 7 > 5, a tabela do professor VAI redimensionar (rehash) automaticamente.

        IntKeyExtractor<Integer> ext = id -> id;
        CriaHash<Integer> tabela = new CriaHash<>(ext, 5);

        int[] cidades = {1, 2, 3, 4, 5, 6, 7};

        for(int c : cidades) {
            tabela.inserirEnderecoAberto(c);
        }

        System.out.println("Tabela Final (Note que o tamanho cresceu):");
        tabela.printTabela();
    }

    // 8. Batgirl (Busca)
    public static void exercicio8() {
        System.out.println("\n=== 8. Batgirl (Missões) ===");
        IntKeyExtractor<Integer> ext = id -> id;
        CriaHash<Integer> tabela = new CriaHash<>(ext, 10);

        tabela.inserirEnderecoAberto(101);
        tabela.inserirEnderecoAberto(202);
        tabela.inserirEnderecoAberto(303);
        tabela.inserirEnderecoAberto(404);
        tabela.inserirEnderecoAberto(505);

        int busca = 303;
        System.out.println("Buscando missão " + busca + "...");
        Integer resultado = tabela.buscarEnderecoAberto(busca);

        if(resultado != null) System.out.println("Missão encontrada!");
        else System.out.println("Missão NÃO encontrada.");

        int buscaFalha = 999;
        System.out.println("Buscando missão " + buscaFalha + "...");
        if(tabela.buscarEnderecoAberto(buscaFalha) != null) System.out.println("Encontrada!");
        else System.out.println("Não encontrada.");
    }

    // 9. Questão (Strings Enigmáticas)
    public static void exercicio9() {
        System.out.println("\n=== 9. Questão (Palavras Secretas) ===");
        // Strings ASCII sum, Tamanho 11
        IntKeyExtractor<String> asciiExtractor = nome -> {
            int soma = 0;
            for(char c : nome.toCharArray()) soma += c;
            return soma;
        };

        CriaHash<String> tabela = new CriaHash<>(asciiExtractor, 11);
        String[] palavras = {"oraculo", "sombra", "codigo", "iluminatti", "agenda"};

        for(String p : palavras) {
            tabela.inserirEnderecoAberto(p);
        }
        tabela.printTabela();
    }

    // 10. Ciborgue (Validar chaves)
    public static void exercicio10() {
        System.out.println("\n=== 10. Ciborgue (Chaves Coringa) ===");
        // Tamanho 13. Inserir 8 válidas.
        IntKeyExtractor<Integer> ext = id -> id;
        CriaHash<Integer> tabela = new CriaHash<>(ext, 13);

        int[] validas = {13, 26, 39, 14, 15, 100, 200, 300};
        for(int v : validas) tabela.inserirEnderecoAberto(v);

        int[] tentativasCoringa = {13, 999, 100};
        System.out.println("Verificando chaves do Coringa:");

        for(int tentativa : tentativasCoringa) {
            boolean existe = tabela.buscarEnderecoAberto(tentativa) != null;
            System.out.println("Chave " + tentativa + " é válida? " + existe);
        }
    }
}