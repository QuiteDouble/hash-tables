import java.util.Scanner;

public class Main {
    
    private static <T> void printSet(Set<T> set) {

        System.out.print("[ ");
        for (T item : set) {
            System.out.printf("%s ", item.toString());
        }
        System.out.println("]");
    }

    private static void testSet(Scanner sc, Set<String> set) {

        while (sc.hasNext()) {

            String command = sc.next();
            switch (command) {
                case "add":
                {
                    String item = sc.next();
                    set.add(item);
                    break;
                }
                case "contains":
                {
                    String item = sc.next();
                    boolean itemExists = set.contains(item);
                    System.out.printf("contains(%s) -> %s\n", item, itemExists);
                    break;
                }
                case "size":
                {
                    int size = set.size();
                    System.out.printf("size() -> %d\n", size);
                    break;
                }
                case "isEmpty":
                {
                    boolean empty = set.isEmpty();
                    System.out.printf("isEmpty() -> %s\n", empty);
                    break;
                }
                case "print":
                {
                    printSet(set);
                }
            }
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String type = sc.next();
        Set<String> set = null;
        if (type.equals("sc")) {
            set = new HashSetSC<>();
        } else if (type.equals("lp")) {
            set = new HashSetLP<>();
        }

        if (set != null) {
            testSet(sc, set);
        }
    }
}
