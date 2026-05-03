import java.util.Random;

class MyTestingClass {
    private int id;
    private String name;

    public MyTestingClass(int id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * Custom hashCoвe — NOT using Objects.hash() or any default helper.
     *
     * Strategy: polynomial rolling hash over the characters of `name`,
     * combined with `id`, to achieve uniform bucket distribution.
     *
     *   hash = id * PRIME1
     *        + Σ (name[i] * PRIME2^i)   (mod large prime avoids clustering)
     */
    @Override
    public int hashCode() {
        final int PRIME1 = 31;
        final int PRIME2 = 37;

        int result = id * PRIME1;
        int power  = 1;

        for (int i = 0; i < name.length(); i++) {
            result += name.charAt(i) * power;
            power  *= PRIME2;
        }

        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof MyTestingClass)) return false;
        MyTestingClass other = (MyTestingClass) obj;
        return this.id == other.id && this.name.equals(other.name);
    }

    @Override
    public String toString() {
        return "MyTestingClass{id=" + id + ", name='" + name + "'}";
    }
}

class Student {
    private String firstName;
    private int    gpa;

    public Student(String firstName, int gpa) {
        this.firstName = firstName;
        this.gpa       = gpa;
    }

    @Override
    public String toString() {
        return "Student{name='" + firstName + "', gpa=" + gpa + "}";
    }
}

public class HashTableTest {

    public static void main(String[] args) {

        MyHashTable<MyTestingClass, Student> table = new MyHashTable<>();

        Random rng        = new Random(42);
        String[] names    = {"Abdulla","Maksat","Miras","Azamat","Dauren",
                "Danyar","Matvey","Bakyt","Miroslav","Amanat"};

        for (int i = 0; i < 10_000; i++) {
            int    id      = rng.nextInt(Integer.MAX_VALUE);
            String name    = names[rng.nextInt(names.length)];
            int    gpa     = rng.nextInt(100);
            String fName   = names[rng.nextInt(names.length)];

            table.put(new MyTestingClass(id, name), new Student(fName, gpa));
        }

        System.out.println("Total elements inserted: " + table.getSize());
        System.out.println("\n── Bucket distribution ──");
        table.printBucketSizes();

        MyTestingClass key = new MyTestingClass(1, "Matvey");
        table.put(key, new Student("Maksat", 70));

        System.out.println("\nSmoke tests");
        System.out.println("get existing key : " + table.get(key));
        System.out.println("contains Student : " + table.contains(new Student("Maksat", 70)));
        System.out.println("getKey by value  : " + table.getKey(new Student("Maksat", 70)));

        table.remove(key);
        System.out.println("after remove     : " + table.get(key));   // null
    }
}