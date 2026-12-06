import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.List;
import java.util.StringJoiner;

public class Main {
    record Request(int id, String title, int priority) {
        @Override
        public String toString() {
            return id + "(" + priority + ")";
        }
    }

    static class TreeNode {
        Request request;
        TreeNode left;
        TreeNode right;

        TreeNode(Request request) {
            this.request = request;
        }
    }

    record SearchResult(Request request, List<Integer> path) {}

    static TreeNode insert(TreeNode root, Request request) {
        if (root == null) return new TreeNode(request);
        if (request.id() < root.request.id()) {
            root.left = insert(root.left, request);
        } else if (request.id() > root.request.id()) {
            root.right = insert(root.right, request);
        }
        return root;
    }

    static List<Request> pre_order(TreeNode root) {
        List<Request> result = new ArrayList<>();
        preOrder(root, result);
        return result;
    }

    static void preOrder(TreeNode root, List<Request> result) {
        if (root == null) return;
        result.add(root.request);
        preOrder(root.left, result);
        preOrder(root.right, result);
    }

    static List<Request> in_order(TreeNode root) {
        List<Request> result = new ArrayList<>();
        inOrder(root, result);
        return result;
    }

    static void inOrder(TreeNode root, List<Request> result) {
        if (root == null) return;
        inOrder(root.left, result);
        result.add(root.request);
        inOrder(root.right, result);
    }

    static List<Request> post_order(TreeNode root) {
        List<Request> result = new ArrayList<>();
        postOrder(root, result);
        return result;
    }

    static void postOrder(TreeNode root, List<Request> result) {
        if (root == null) return;
        postOrder(root.left, result);
        postOrder(root.right, result);
        result.add(root.request);
    }

    static List<Request> level_order(TreeNode root) {
        List<Request> result = new ArrayList<>();
        ArrayDeque<TreeNode> queue = new ArrayDeque<>();
        if (root != null) queue.add(root);
        while (!queue.isEmpty()) {
            TreeNode node = queue.remove();
            result.add(node.request);
            if (node.left != null) queue.add(node.left);
            if (node.right != null) queue.add(node.right);
        }
        return result;
    }

    static void printTreeLevels(TreeNode root) {
        ArrayDeque<TreeNode> queue = new ArrayDeque<>();
        if (root != null) queue.add(root);
        while (!queue.isEmpty()) {
            int size = queue.size();
            StringJoiner line = new StringJoiner(", ");
            for (int i = 0; i < size; i++) {
                TreeNode node = queue.remove();
                line.add(node.request.toString());
                if (node.left != null) queue.add(node.left);
                if (node.right != null) queue.add(node.right);
            }
            System.out.println(line);
        }
    }

    static SearchResult search(TreeNode root, int requestId) {
        List<Integer> path = new ArrayList<>();
        while (root != null) {
            path.add(root.request.id());
            if (requestId == root.request.id()) return new SearchResult(root.request, path);
            root = requestId < root.request.id() ? root.left : root.right;
        }
        return new SearchResult(null, path);
    }

    static Request find_min(TreeNode root) {
        if (root == null) return null;
        while (root.left != null) root = root.left;
        return root.request;
    }

    static Request find_max(TreeNode root) {
        if (root == null) return null;
        while (root.right != null) root = root.right;
        return root.request;
    }

    static int count_nodes(TreeNode root) {
        if (root == null) return 0;
        return 1 + count_nodes(root.left) + count_nodes(root.right);
    }

    static int count_leaves(TreeNode root) {
        if (root == null) return 0;
        if (root.left == null && root.right == null) return 1;
        return count_leaves(root.left) + count_leaves(root.right);
    }

    static int height(TreeNode root) {
        if (root == null) return 0;
        return 1 + Math.max(height(root.left), height(root.right));
    }

    static int get_depth(TreeNode root, int requestId) {
        int depth = 0;
        while (root != null) {
            if (requestId == root.request.id()) return depth;
            root = requestId < root.request.id() ? root.left : root.right;
            depth++;
        }
        return -1;
    }

    static boolean validate_bst(TreeNode root) {
        return validate(root, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    static boolean validate(TreeNode root, long min, long max) {
        if (root == null) return true;
        int id = root.request.id();
        if (id <= min || id >= max) return false;
        return validate(root.left, min, id) && validate(root.right, id, max);
    }

    static TreeNode delete(TreeNode root, int requestId) {
        if (root == null) return null;
        if (requestId < root.request.id()) {
            root.left = delete(root.left, requestId);
        } else if (requestId > root.request.id()) {
            root.right = delete(root.right, requestId);
        } else {
            if (root.left == null) return root.right;
            if (root.right == null) return root.left;
            // Замена симметричным преемником: минимальной заявкой правого поддерева.
            root.request = find_min(root.right);
            root.right = delete(root.right, root.request.id());
        }
        return root;
    }

    static int compare(Request a, Request b) {
        int result = Integer.compare(a.priority(), b.priority());
        return result != 0 ? result : Integer.compare(a.id(), b.id());
    }

    static void swap(Request[] data, int i, int j) {
        Request temp = data[i];
        data[i] = data[j];
        data[j] = temp;
    }

    static void sift_down(Request[] data, int heapSize, int index) {
        while (index < heapSize / 2) {
            int left = 2 * index + 1;
            int right = left + 1;
            int largest = index;
            if (compare(data[left], data[largest]) > 0) largest = left;
            if (right < heapSize && compare(data[right], data[largest]) > 0) largest = right;
            if (largest == index) break;
            swap(data, index, largest);
            index = largest;
        }
    }

    static void build_max_heap(Request[] data) {
        for (int i = data.length / 2 - 1; i >= 0; i--) {
            sift_down(data, data.length, i);
        }
    }

    static boolean is_max_heap(Request[] data) {
        for (int i = 1; i < data.length; i++) {
            if (compare(data[(i - 1) / 2], data[i]) < 0) return false;
        }
        return true;
    }

    static void heap_sort(Request[] data) {
        build_max_heap(data);
        for (int i = data.length - 1; i > 0; i--) {
            swap(data, 0, i);
            sift_down(data, i, 0);
        }
    }

    static void printHeapLevels(Request[] data) {
        int index = 0;
        int size = 1;
        while (index < data.length) {
            StringJoiner line = new StringJoiner(", ");
            int end = index + Math.min(size, data.length - index);
            while (index < end) line.add(data[index++].toString());
            System.out.println(line);
            if (index < data.length) size = (int) Math.min(2L * size, data.length - index);
        }
    }

    static List<Integer> ids(List<Request> requests) {
        List<Integer> result = new ArrayList<>();
        for (Request request : requests) result.add(request.id());
        return result;
    }

    static void printState(String operation, TreeNode root) {
        System.out.println("\n" + operation);
        System.out.println("Симметричный обход: " + ids(in_order(root)));
        System.out.println("Количество узлов: " + count_nodes(root));
        System.out.println("Высота: " + height(root));
        System.out.println("validate_bst: " + validate_bst(root));
    }

    static void printSearch(TreeNode root, int id) {
        SearchResult result = search(root, id);
        Request request = result.request();
        System.out.println("Поиск " + id + ": " + (request == null ? "не найдено" : request + " " + request.title()));
        System.out.println("Путь: " + result.path());
    }

    static void check(boolean condition) {
        if (!condition) throw new IllegalStateException("Контрольная проверка не пройдена");
    }

    static void testDeleteRoot() {
        TreeNode root = new TreeNode(new Request(2, "Корень", 1));
        root = insert(root, new Request(1, "Левый", 2));
        root = insert(root, new Request(3, "Правый", 3));
        root = delete(root, 2);
        check(root.request.id() == 3 && root.request.title().equals("Правый") && count_nodes(root) == 2 && validate_bst(root));
        root = delete(root, 3);
        check(root.request.id() == 1 && count_nodes(root) == 1);
        root = delete(root, 1);
        check(root == null);
    }

    public static void main(String[] args) {
        Request[] requests = {
            new Request(50, "Ошибка оплаты", 9),
            new Request(30, "Сброс пароля", 4),
            new Request(70, "Интеграция API", 13),
            new Request(20, "Изменение профиля", 2),
            new Request(40, "Ошибка отчёта", 7),
            new Request(60, "Настройка уведомлений", 11),
            new Request(80, "Сбой сервера", 15),
            new Request(10, "Удаление аккаунта", 1),
            new Request(25, "Проблема входа", 3),
            new Request(35, "Экспорт данных", 5),
            new Request(45, "Возврат платежа", 8),
            new Request(55, "Подключение тарифа", 10),
            new Request(65, "Ошибка синхронизации", 12),
            new Request(75, "Недоступна база данных", 14),
            new Request(90, "Обновление реквизитов", 6)
        };
        TreeNode root = null;
        for (Request request : requests) root = insert(root, request);

        System.out.println("Этап 1. Дерево по уровням");
        printTreeLevels(root);

        System.out.println("\nЭтап 2. Обходы дерева");
        System.out.println("Прямой: " + ids(pre_order(root)));
        System.out.println("Симметричный: " + ids(in_order(root)));
        System.out.println("Обратный: " + ids(post_order(root)));
        System.out.println("Уровневый: " + ids(level_order(root)));
        check(ids(pre_order(root)).equals(List.of(50,30,20,10,25,40,35,45,70,60,55,65,80,75,90)));
        check(ids(in_order(root)).equals(List.of(10,20,25,30,35,40,45,50,55,60,65,70,75,80,90)));
        check(ids(post_order(root)).equals(List.of(10,25,20,35,45,40,30,55,65,60,75,90,80,70,50)));
        check(ids(level_order(root)).equals(List.of(50,30,70,20,40,60,80,10,25,35,45,55,65,75,90)));

        System.out.println("\nЭтап 3. Поиск и анализ дерева");
        printSearch(root, 65);
        printSearch(root, 99);
        System.out.println("Минимальный ID: " + find_min(root).id());
        System.out.println("Максимальный ID: " + find_max(root).id());
        System.out.println("Количество узлов: " + count_nodes(root));
        System.out.println("Количество листьев: " + count_leaves(root));
        System.out.println("Высота: " + height(root));
        System.out.println("Глубина узла 65: " + get_depth(root, 65));
        System.out.println("validate_bst: " + validate_bst(root));
        check(count_nodes(root) == 15 && count_leaves(root) == 8 && height(root) == 4 && get_depth(root,65) == 3 && validate_bst(root));
        check(find_min(root).id() == 10 && find_max(root).id() == 90);
        check(search(root,65).path().equals(List.of(50,70,60,65)) && search(root,99).request() == null);

        System.out.println("\nЭтап 4. Изменение дерева");
        root = insert(root, new Request(37, "Утечка данных", 16));
        printState("Добавление 37", root);
        List<Request> before = in_order(root);
        root = insert(root, new Request(50, "Дубликат", 100));
        check(before.equals(in_order(root)));
        printState("Добавление 50: дубликат отклонён", root);
        for (int id : new int[]{10, 35, 70, 999}) {
            before = in_order(root);
            root = delete(root, id);
            if (id == 999) check(before.equals(in_order(root)));
            check(validate_bst(root));
            printState(id == 999 ? "Удаление 999: заявка отсутствует" : "Удаление " + id, root);
        }
        check(ids(in_order(root)).equals(List.of(20,25,30,37,40,45,50,55,60,65,75,80,90)));
        check(count_nodes(root) == 13 && height(root) == 4);
        testDeleteRoot();
        System.out.println("Удаление корня: проверка пройдена на отдельном дереве");

        System.out.println("\nЭтап 5. Построение двоичной кучи");
        Request[] data = in_order(root).toArray(new Request[0]);
        System.out.println("Исходный массив: " + Arrays.toString(data));
        build_max_heap(data);
        System.out.println("Максимальная куча: " + Arrays.toString(data));
        printHeapLevels(data);
        System.out.println("is_max_heap: " + is_max_heap(data));
        check(is_max_heap(data));

        System.out.println("\nЭтап 6. Сортировка кучей");
        heap_sort(data);
        System.out.println("Отсортированный массив: " + Arrays.toString(data));
        System.out.println("ID | Наименование | Приоритет");
        for (int i = 0; i < data.length; i++) {
            Request r = data[i];
            if (i > 0) check(compare(data[i - 1], r) <= 0);
            System.out.println(r.id() + " | " + r.title() + " | " + r.priority());
        }
        System.out.println("Все контрольные проверки пройдены.");
    }
}
