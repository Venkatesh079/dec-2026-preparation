import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class StreamsCollectionsDemo {
    record Employee(int id, String name, String department, int salary) { }

    public static void main(String[] args) {
        List<String> skills = List.of("Java", "SQL", "Java", "Python");
        System.out.println("Unique skills: " + new LinkedHashSet<>(skills));

        List<Employee> employees = List.of(
            new Employee(1, "Ada", "Engineering", 120_000),
            new Employee(2, "Bob", "Sales", 80_000),
            new Employee(3, "Cara", "Engineering", 100_000),
            new Employee(4, "Dan", "Sales", 90_000),
            new Employee(5, "Eva", "HR", 70_000));

        Map<String, List<String>> namesByDepartment = employees.stream()
            .collect(Collectors.groupingBy(Employee::department, TreeMap::new,
                Collectors.mapping(Employee::name, Collectors.toList())));
        System.out.println("Engineering: " + namesByDepartment.get("Engineering"));

        Map<String, Long> headcount = employees.stream()
            .collect(Collectors.groupingBy(Employee::department,
                TreeMap::new, Collectors.counting()));
        System.out.println("Headcount: " + headcount);

        Map<String, Integer> highestSalary = employees.stream()
            .collect(Collectors.toMap(Employee::department, Employee::salary,
                Integer::max, TreeMap::new));
        System.out.println("Highest salaries: " + highestSalary);

        List<String> topThree = employees.stream()
            .sorted(Comparator.comparingInt(Employee::salary).reversed()
                .thenComparing(Employee::name))
            .limit(3)
            .map(Employee::name)
            .toList();
        System.out.println("Top three: " + topThree);

        int secondDistinct = employees.stream()
            .map(Employee::salary)
            .distinct()
            .sorted(Comparator.reverseOrder())
            .skip(1)
            .findFirst()
            .orElse(-1);
        System.out.println("Second distinct salary: " + secondDistinct);
    }
}
