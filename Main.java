import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.security.SecureRandom;

public class Main {

    // Tipos de colecciones
    enum CollectionType { SMALL_100, BIG_50K, BIG_100K, BIG_100K_1_TO_5 }

    // Modo de uso: arrays, arraylist, o mixto
    enum Mode { ARRAYS, ARRAYLIST, MIXED }

    // Implementacion de arraylist
    static class MyArrayList {
        private int[] data;
        private int size;

        public MyArrayList() {
            data = new int[16];
            size = 0;
        }

        public void add(int v) {
            if (size == data.length) {
                int newLen = data.length * 2;
                int[] n = new int[newLen];
                for (int i = 0; i < data.length; i++) n[i] = data[i];
                data = n;
            }
            data[size++] = v;
        }

        public int get(int i) { return data[i]; }

        public void set(int i, int v) { data[i] = v; }

        public int size() { return size; }

        public int[] toArray() {
            int[] out = new int[size];
            for (int i = 0; i < size; i++) out[i] = data[i];
            return out;
        }

        public static MyArrayList fromArray(int[] arr) {
            MyArrayList a = new MyArrayList();
            for (int i = 0; i < arr.length; i++) a.add(arr[i]);
            return a;
        }


        public void replaceFromArray(int[] arr) {
            if (data.length < arr.length) data = new int[arr.length];
            for (int i = 0; i < arr.length; i++) data[i] = arr[i];
            size = arr.length;
        }
    }

    // Métricas por algoritmo
    static class Metrics {
        private long completedCollections = 0;
        private long totalTimeMs = 0;
        private long cntSmall100 = 0;
        private long cnt50k = 0;
        private long cnt100k = 0;
        private long cnt100k1to5 = 0;

        public synchronized void addResult(CollectionType t, long timeMs) {
            completedCollections++;
            totalTimeMs += timeMs;
            switch (t) {
                case SMALL_100: cntSmall100++; break;
                case BIG_50K: cnt50k++; break;
                case BIG_100K: cnt100k++; break;
                case BIG_100K_1_TO_5: cnt100k1to5++; break;
            }
        }

        public synchronized long getCompleted() { return completedCollections; }
        public synchronized double avgTime() {
            if (completedCollections == 0) return Double.POSITIVE_INFINITY;
            return (double) totalTimeMs / (double) completedCollections;
        }
        public synchronized long getCountByType(CollectionType t) {
            switch (t) {
                case SMALL_100: return cntSmall100;
                case BIG_50K: return cnt50k;
                case BIG_100K: return cnt100k;
                case BIG_100K_1_TO_5: return cnt100k1to5;
            }
            return 0;
        }
        public synchronized boolean completedAllTypes() {
            return cntSmall100 > 0 && cnt50k > 0 && cnt100k > 0 && cnt100k1to5 > 0;
        }
        public synchronized long getTotalTimeMs() { return totalTimeMs; }
    }

    // Implementación de algoritmos de ordenamiento
    static class Sorts {

        // Bubble Sort
        public static void bubbleSort(int[] a) {
            int n = a.length;
            for (int i = 0; i < n - 1; i++) {
                boolean swapped = false;
                for (int j = 0; j < n - 1 - i; j++) {
                    if (a[j] > a[j + 1]) {
                        int t = a[j]; a[j] = a[j + 1]; a[j + 1] = t;
                        swapped = true;
                    }
                }
                if (!swapped) break;
            }
        }

        //
        public static void selectionSort(int[] a) {
            int n = a.length;
            for (int i = 0; i < n - 1; i++) {
                int minIdx = i;
                for (int j = i + 1; j < n; j++) {
                    if (a[j] < a[minIdx]) minIdx = j;
                }
                int t = a[i]; a[i] = a[minIdx]; a[minIdx] = t;
            }
        }

        //
        public static void insertionSort(int[] a) {
            int n = a.length;
            for (int i = 1; i < n; i++) {
                int key = a[i];
                int j = i - 1;
                while (j >= 0 && a[j] > key) {
                    a[j + 1] = a[j];
                    j--;
                }
                a[j + 1] = key;
            }
        }

        //
        public static void mergeSort(int[] a) {
            if (a.length < 2) return;
            int[] aux = new int[a.length];
            mergesortRec(a, aux, 0, a.length - 1);
        }

        private static void mergesortRec(int[] a, int[] aux, int left, int right) {
            if (left >= right) return;
            int mid = left + (right - left) / 2;
            mergesortRec(a, aux, left, mid);
            mergesortRec(a, aux, mid + 1, right);
            merge(a, aux, left, mid, right);
        }

        private static void merge(int[] a, int[] aux, int left, int mid, int right) {
            int i = left, j = mid + 1, k = left;
            while (i <= mid && j <= right) {
                if (a[i] <= a[j]) aux[k++] = a[i++];
                else aux[k++] = a[j++];
            }
            while (i <= mid) aux[k++] = a[i++];
            while (j <= right) aux[k++] = a[j++];
            for (k = left; k <= right; k++) a[k] = aux[k];
        }

        //
        public static void quickSort(int[] a) {
            quickRec(a, 0, a.length - 1);
        }

        private static void quickRec(int[] a, int lo, int hi) {
            if (lo >= hi) return;
            int p = partition(a, lo, hi);
            quickRec(a, lo, p - 1);
            quickRec(a, p + 1, hi);
        }

        private static int partition(int[] a, int lo, int hi) {
            int pivot = a[hi];
            int i = lo;
            for (int j = lo; j < hi; j++) {
                if (a[j] <= pivot) {
                    int t = a[i]; a[i] = a[j]; a[j] = t;
                    i++;
                }
            }
            int t = a[i]; a[i] = a[hi]; a[hi] = t;
            return i;
        }

        //
        public static void heapSort(int[] a) {
            int n = a.length;
            for (int i = n / 2 - 1; i >= 0; i--) heapify(a, n, i);
            for (int i = n - 1; i >= 0; i--) {
                int t = a[0]; a[0] = a[i]; a[i] = t;
                heapify(a, i, 0);
            }
        }

        private static void heapify(int[] a, int n, int i) {
            int largest = i;
            int l = 2 * i + 1;
            int r = 2 * i + 2;
            if (l < n && a[l] > a[largest]) largest = l;
            if (r < n && a[r] > a[largest]) largest = r;
            if (largest != i) {
                int t = a[i]; a[i] = a[largest]; a[largest] = t;
                heapify(a, n, largest);
            }
        }

        //
        public static void bubbleSort(MyArrayList list) {
            int[] a = list.toArray();
            bubbleSort(a);
            list.replaceFromArray(a);
        }
        public static void selectionSort(MyArrayList list) {
            int[] a = list.toArray();
            selectionSort(a);
            list.replaceFromArray(a);
        }
        public static void insertionSort(MyArrayList list) {
            int[] a = list.toArray();
            insertionSort(a);
            list.replaceFromArray(a);
        }
        public static void mergeSort(MyArrayList list) {
            int[] a = list.toArray();
            mergeSort(a);
            list.replaceFromArray(a);
        }
        public static void quickSort(MyArrayList list) {
            int[] a = list.toArray();
            quickSort(a);
            list.replaceFromArray(a);
        }
        public static void heapSort(MyArrayList list) {
            int[] a = list.toArray();
            heapSort(a);
            list.replaceFromArray(a);
        }
    }

    //
    static abstract class SortWorker extends Thread {
        protected Metrics metrics;
        protected long endTimeMs;
        protected SecureRandom rnd = new SecureRandom();
        protected Mode mode;

        public SortWorker(String name, Metrics m, long endTimeMs, Mode mode) {
            super(name);
            this.metrics = m;
            this.endTimeMs = endTimeMs;
            this.mode = mode;
        }

        //
        protected abstract void sortArray(int[] arr);
        //
        protected abstract void sortArrayList(MyArrayList list);

        protected int[] generateArray(CollectionType t) {
            switch (t) {
                case SMALL_100: return genRandomArray(100, Integer.MAX_VALUE);
                case BIG_50K: return genRandomArray(50_000, Integer.MAX_VALUE);
                case BIG_100K: return genRandomArray(100_000, Integer.MAX_VALUE);
                case BIG_100K_1_TO_5: return genRandomArray(100_000, 5);
                default: return new int[0];
            }
        }

        protected MyArrayList generateArrayList(CollectionType t) {
            int[] arr = generateArray(t);
            return MyArrayList.fromArray(arr);
        }

        private int[] genRandomArray(int n, int maxVal) {
            int[] a = new int[n];
            if (maxVal == Integer.MAX_VALUE) {
                for (int i = 0; i < n; i++) a[i] = Math.abs(rnd.nextInt());
            } else {
                for (int i = 0; i < n; i++) a[i] = (Math.abs(rnd.nextInt()) % maxVal) + 1;
            }
            return a;
        }

        @Override
        public void run() {
            CollectionType[] types = new CollectionType[] {
                    CollectionType.SMALL_100,
                    CollectionType.BIG_50K,
                    CollectionType.BIG_100K,
                    CollectionType.BIG_100K_1_TO_5
            };
            int idx = 0;
            boolean useArray = true; // solo para modo MIXED
            while (System.currentTimeMillis() < endTimeMs && !Thread.currentThread().isInterrupted()) {
                CollectionType t = types[idx % types.length];
                idx++;

                if (mode == Mode.ARRAYS) {
                    int[] arr = generateArray(t);
                    long start = System.currentTimeMillis();
                    try {
                        sortArray(arr);
                    } catch (Throwable tr) {
                        System.err.println("Error en " + getName() + " sobre array: " + tr.getMessage());
                        break;
                    }
                    long end = System.currentTimeMillis();
                    metrics.addResult(t, end - start);
                } else if (mode == Mode.ARRAYLIST) {
                    MyArrayList list = generateArrayList(t);
                    long start = System.currentTimeMillis();
                    try {
                        sortArrayList(list);
                    } catch (Throwable tr) {
                        System.err.println("Error en " + getName() + " sobre ArrayList: " + tr.getMessage());
                        break;
                    }
                    long end = System.currentTimeMillis();
                    metrics.addResult(t, end - start);
                } else { // MIXED
                    if (useArray) {
                        int[] arr = generateArray(t);
                        long start = System.currentTimeMillis();
                        try {
                            sortArray(arr);
                        } catch (Throwable tr) {
                            System.err.println("Error en " + getName() + " sobre array: " + tr.getMessage());
                            break;
                        }
                        long end = System.currentTimeMillis();
                        metrics.addResult(t, end - start);
                    } else {
                        MyArrayList list = generateArrayList(t);
                        long start = System.currentTimeMillis();
                        try {
                            sortArrayList(list);
                        } catch (Throwable tr) {
                            System.err.println("Error en " + getName() + " sobre ArrayList: " + tr.getMessage());
                            break;
                        }
                        long end = System.currentTimeMillis();
                        metrics.addResult(t, end - start);
                    }
                    useArray = !useArray;
                }

                //
                try { Thread.sleep(1); } catch (InterruptedException ie) { break; }
            }
        }
    }

    //
    static class BubbleWorker extends SortWorker {
        public BubbleWorker(Metrics m, long endTimeMs, Mode mode) { super("Bubble", m, endTimeMs, mode); }
        protected void sortArray(int[] arr) { Sorts.bubbleSort(arr); }
        protected void sortArrayList(MyArrayList list) { Sorts.bubbleSort(list); }
    }
    static class SelectionWorker extends SortWorker {
        public SelectionWorker(Metrics m, long endTimeMs, Mode mode) { super("Selection", m, endTimeMs, mode); }
        protected void sortArray(int[] arr) { Sorts.selectionSort(arr); }
        protected void sortArrayList(MyArrayList list) { Sorts.selectionSort(list); }
    }
    static class InsertionWorker extends SortWorker {
        public InsertionWorker(Metrics m, long endTimeMs, Mode mode) { super("Insertion", m, endTimeMs, mode); }
        protected void sortArray(int[] arr) { Sorts.insertionSort(arr); }
        protected void sortArrayList(MyArrayList list) { Sorts.insertionSort(list); }
    }
    static class MergeWorker extends SortWorker {
        public MergeWorker(Metrics m, long endTimeMs, Mode mode) { super("Merge", m, endTimeMs, mode); }
        protected void sortArray(int[] arr) { Sorts.mergeSort(arr); }
        protected void sortArrayList(MyArrayList list) { Sorts.mergeSort(list); }
    }
    static class QuickWorker extends SortWorker {
        public QuickWorker(Metrics m, long endTimeMs, Mode mode) { super("Quick", m, endTimeMs, mode); }
        protected void sortArray(int[] arr) { Sorts.quickSort(arr); }
        protected void sortArrayList(MyArrayList list) { Sorts.quickSort(list); }
    }
    static class HeapWorker extends SortWorker {
        public HeapWorker(Metrics m, long endTimeMs, Mode mode) { super("Heap", m, endTimeMs, mode); }
        protected void sortArray(int[] arr) { Sorts.heapSort(arr); }
        protected void sortArrayList(MyArrayList list) { Sorts.heapSort(list); }
    }

    // Clase para ordenar resultados (nombre + métricas)
    static class AlgorithmResult {
        String name;
        Metrics metrics;
        AlgorithmResult(String n, Metrics m) { name = n; metrics = m; }
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("=== Proyecto Final  ===");
        System.out.println("Modos disponibles:");
        System.out.println("  1 - ARRAYS (solo int[])");
        System.out.println("  2 - ARRAYLIST (solo MyArrayList)");
        System.out.println("  3 - MIXED (alternar entre ambos)");
        System.out.print("Elige modo (1/2/3) y pulsa Enter: ");
        String modeLine = br.readLine();
        Mode mode = Mode.MIXED;
        if (modeLine != null && modeLine.trim().length() > 0) {
            if (modeLine.trim().equals("1")) mode = Mode.ARRAYS;
            else if (modeLine.trim().equals("2")) mode = Mode.ARRAYLIST;
            else mode = Mode.MIXED;
        }

        System.out.print("Ingresa el tiempo total de ejecución (segundos), por ejemplo 60: ");
        String input = br.readLine();
        long seconds = 60;
        try {
            seconds = Long.parseLong(input.trim());
            if (seconds <= 0) seconds = 60;
        } catch (Exception e) {
            System.out.println("Entrada inválida. Usando 60s por defecto.");
            seconds = 60;
        }

        long endTime = System.currentTimeMillis() + seconds * 1000L;

        // Crear métricas
        Metrics mBubble = new Metrics();
        Metrics mSelection = new Metrics();
        Metrics mInsertion = new Metrics();
        Metrics mMerge = new Metrics();
        Metrics mQuick = new Metrics();
        Metrics mHeap = new Metrics();

        // Crear y arrancar hilos
        SortWorker wBubble = new BubbleWorker(mBubble, endTime, mode);
        SortWorker wSelection = new SelectionWorker(mSelection, endTime, mode);
        SortWorker wInsertion = new InsertionWorker(mInsertion, endTime, mode);
        SortWorker wMerge = new MergeWorker(mMerge, endTime, mode);
        SortWorker wQuick = new QuickWorker(mQuick, endTime, mode);
        SortWorker wHeap = new HeapWorker(mHeap, endTime, mode);

        wBubble.start();
        wSelection.start();
        wInsertion.start();
        wMerge.start();
        wQuick.start();
        wHeap.start();

        // Esperar
        while (System.currentTimeMillis() < endTime) {
            try { Thread.sleep(200); } catch (InterruptedException ie) { break; }
        }

        // Interrumpir y unir
        wBubble.interrupt(); wSelection.interrupt(); wInsertion.interrupt();
        wMerge.interrupt(); wQuick.interrupt(); wHeap.interrupt();

        wBubble.join(); wSelection.join(); wInsertion.join();
        wMerge.join(); wQuick.join(); wHeap.join();

        // Recolectar resultados
        AlgorithmResult[] results = new AlgorithmResult[] {
                new AlgorithmResult("Bubble Sort", mBubble),
                new AlgorithmResult("Selection Sort", mSelection),
                new AlgorithmResult("Insertion Sort", mInsertion),
                new AlgorithmResult("Merge Sort", mMerge),
                new AlgorithmResult("Quick Sort", mQuick),
                new AlgorithmResult("Heap Sort", mHeap)
        };

        // Imprimir métricas
        System.out.println("\n--- RESULTADOS (modo=" + mode + ", tiempo total = " + seconds + " s) ---\n");
        for (int i = 0; i < results.length; i++) {
            AlgorithmResult r = results[i];
            printMetrics(r.name, r.metrics);
        }

        // Mostrar cuáles completaron al menos una de cada tipo
        System.out.println("Algoritmos que completaron al menos una colección de CADA tipo:");
        boolean any = false;
        for (int i = 0; i < results.length; i++) {
            if (results[i].metrics.completedAllTypes()) {
                System.out.println(" - " + results[i].name);
                any = true;
            }
        }
        if (!any) System.out.println("  (ninguno completó todas las colecciones al menos una vez en el tiempo dado)");

        // Ordenar por promedio
        for (int i = 0; i < results.length - 1; i++) {
            for (int j = 0; j < results.length - 1 - i; j++) {
                if (results[j].metrics.avgTime() > results[j + 1].metrics.avgTime()) {
                    AlgorithmResult tmp = results[j]; results[j] = results[j + 1]; results[j + 1] = tmp;
                }
            }
        }

        System.out.println("\nRanking (más eficiente -> menos eficiente) según tiempo promedio por colección (ms):");
        for (int i = 0; i < results.length; i++) {
            AlgorithmResult r = results[i];
            double avg = r.metrics.avgTime();
            String avgStr = Double.isInfinite(avg) ? "N/A" : String.format("%.2f", avg);
            System.out.printf("%d) %s — promedio %s ms — colecciones completadas: %d\n",
                    i + 1, r.name, avgStr, r.metrics.getCompleted());
        }

        System.out.println("\nFIN. Usa estos resultados para tu reporte y presentación.");
    }

    static void printMetrics(String name, Metrics m) {
        System.out.println(name + ":");
        System.out.println("  - Colecciones completadas (total): " + m.getCompleted());
        double avg = m.avgTime();
        if (Double.isInfinite(avg)) System.out.println("  - Promedio: N/A (no completó ninguna colección)");
        else System.out.printf("  - Promedio tiempo por colección: %.2f ms\n", avg);
        System.out.println("    • SMALL_100: " + m.getCountByType(CollectionType.SMALL_100));
        System.out.println("    • BIG_50K: " + m.getCountByType(CollectionType.BIG_50K));
        System.out.println("    • BIG_100K: " + m.getCountByType(CollectionType.BIG_100K));
        System.out.println("    • BIG_100K_1_TO_5: " + m.getCountByType(CollectionType.BIG_100K_1_TO_5));
        System.out.println();
    }
}
