package com.student;

import java.util.ArrayList;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.Map;



public class Main 
{

	public static void main(String[] args) 
	{
		List<Student> studentList = new ArrayList<>();
		
		studentList.add(new Student(101, "Saiganesh", 22, 75.5));
		studentList.add(new Student(102, "J J Jayalalitha", 20, 72.5));
		studentList.add(new Student(103, "Santhosh", 23, 45.0));
		studentList.add(new Student(104, "Bussy Anand", 21, 88.0));
		studentList.add(new Student(105, "Sattai Duraimurugan", 19, 92.5));
		studentList.add(new Student(106, "Donald John Trump", 24, 60.0));
		studentList.add(new Student(107, "Sebastian Seeman", 22, 78.5));
		studentList.add(new Student(108, "Poiyamozhi", 21, 40.0));
		studentList.add(new Student(109, "Inbanithi", 20, 85.0));
		studentList.add(new Student(110, "Royapuram Sekhar Babu", 20, 95.0));
		studentList.add(new Student(111, "E.P.S", 22, 55.0));
		studentList.add(new Student(112, "Nedumaran Rajaangam", 19, 30.0));
		studentList.add(new Student(113, "O.P.S", 23, 82.0));
		studentList.add(new Student(114, "Rocket Raja", 21, 74.0));
		studentList.add(new Student(115, "Rahul Gandhi", 20, 91.0));
		studentList.add(new Student(116, "Muthuvel Pandian", 22, 68.5));
		studentList.add(new Student(117, "Stalin", 24, 48.0));
		studentList.add(new Student(118, "Kaviya Maran", 21, 89.5));
		studentList.add(new Student(119, "Anirudh", 23, 76.0));
		studentList.add(new Student(120, "Sai Abyankar", 19, 99.0));
		
			studentList
			.stream()
			.map(Student -> Student.getName())
			.forEach(name -> System.out.println(name));
		
			System.out.println();
			System.out.println("2.List of students name whore scored more that 75");
			
			studentList
			.stream()
			.filter(Student -> Student.getMark()>= 75)
			.map(Student -> Student.getName())
			.forEach(name -> System.out.println(name));
			
			System.out.println();
			System.out.println("3.List of Student name where age is more than 21");
			
			studentList
			.stream()
			.filter(Student -> Student.getAge()>= 21)
			.map(Student -> Student.getName())
			.forEach(name -> System.out.println(name));
			
			System.out.println();
			System.out.println("4.List of Student where asc ending order");
			
			studentList
			.stream()
			.sorted((s1,s2)-> Double.compare(s1.getMark(), s2.getMark()))
			.forEach(Student -> System.out.println(Student.getName()));
			
			System.out.println();
			System.out.println("5.List of Student where descesding order ");
			
			studentList
			.stream()
			.sorted((s1,s2)-> Double.compare(s2.getMark(), s1.getMark()))
			.forEach(Student -> System.out.println(Student.getName()));
			
			System.out.println();
			System.out.println("6.Student who got highest mark");
			
			/*studentList
			.stream()
			.sorted((s1,s2)-> Double.compare(s2.getMark(), s1.getMark()))  '' this will get the first name of the descending order
			.limit(1)
			.forEach(Student -> System.out.println(Student.getName()));	*/
			
			Optional<Student> topStudent = studentList.stream()
			.max((s1,s2)-> Double.compare(s1.getMark(), s2.getMark()));
			topStudent.ifPresent(Student -> System.out.println(Student.getName())); 
			
			System.out.println();
			System.out.println("7.Student who got lowest mark");
			
			/*studentList
			.stream()
			.sorted((s1,s2)-> Double.compare(s1.getMark(), s2.getMark()))
			.limit(1)
			.forEach(Student -> System.out.println(Student.getName()));	*/
			
			Optional<Student> topStudent1 = studentList.stream()
			.min((s1,s2)-> Double.compare(s2.getMark(), s1.getMark())); 
			topStudent1.ifPresent(Student -> System.out.println(Student.getName())); 
			
			System.out.println();
			System.out.println("8.How may students have passed");
			
			long count =
			studentList
			.stream()
			.filter(Student -> Student.getMark()>= 50)
			.count();
			
			System.out.println(count);
			
			System.out.println();
			System.out.println("9.Calculate the average mark");
			
			/* Double average	=
			studentList
			.stream()
			.mapToDouble(Student ->	Student.getMark()) //this to double is used to map double
			.average()
			.orElse(0.0); 
			
			System.out.println(average); */
			
			System.out.println(
			studentList
			.stream()
			.mapToDouble(Student ->	Student.getMark()) //this to double is used to map double
			.average()
			.orElse(0.0)  //this is used for if the list is empty means it have to will not get confused
			);
			
			System.out.println();
			System.out.println("10.List the students who got above 80");
			
			List<String> topStudents =
			studentList
			.stream()
			.filter(Student -> Student.getMark()>= 80)
			.map(Student -> Student.getName())
			.collect(Collectors.toList());
			
			System.out.println(topStudents);
			
			
			System.out.println();
			System.out.println();
		
			//task 22
			
			System.out.println();
			System.out.println("Task 2");
			System.out.println();
			System.out.println("1.Top 3 students based on marks");
			
			studentList
			.stream()
			.sorted((s1,s2) -> Double.compare(s2.getMark(), s1.getMark()))
			.limit(3)
			.forEach(Student -> System.out.println(Student.getName()));
			
			System.out.println();
			System.out.println("2.Student who got second highest mark");
			
			String studentName =
			studentList
			.stream()
			.sorted((s1,s2)->Double.compare(s2.getMark(), s1.getMark()))
			.skip(1)
			.map(Student -> Student.getName())
			.findFirst()
			.get();	
			
			System.out.println(studentName);
			
			System.out.println();
			System.out.println("3.Seperate the students by pass and fail groups");
			
			Map<Boolean, List<Student>>
			partitionedStudents = 
			studentList
			.stream()
			.collect(Collectors.partitioningBy(Student -> Student.getMark() >= 50));
			System.out.println("Passed Students ");
			partitionedStudents.get(true)
			.forEach(Student -> System.out.println(Student.getName()));
			System.out.println();
			System.out.println("Failed Students");
			partitionedStudents.get(false)
			.forEach(Student -> System.out.println(Student.getName()));
			
			System.out.println();
			System.out.println("4.Students are grouped based on age");
			
			Map<Integer ,List<Student>>
			groupStudents =
			studentList
			.stream()
			.collect(Collectors.groupingBy(Student ->  Student.getAge()));
			
			groupStudents.forEach((age , students)-> {
				System.out.println("Student of age "+age+ ":");
				students.forEach(Student -> System.out.println(Student.getName()));
			});
			
			/*System.out.println("Students age of 19");
			groupStudents.get(19)
			.forEach(Student -> System.out.println(Student.getName()));
			System.out.println();
			System.out.println("Students age of 20");
			groupStudents.get(20)
			.forEach(Student -> System.out.println(Student.getName()));
			System.out.println();
			System.out.println("Students age of 21");
			groupStudents.get(21)
			.forEach(Student -> System.out.println(Student.getName()));
			System.out.println();
			System.out.println("Students age of 22");
			groupStudents.get(22)
			.forEach(Student -> System.out.println(Student.getName()));
			System.out.println();
			System.out.println("Students age of 23");
			groupStudents.get(23)
			.forEach(Student -> System.out.println(Student.getName()));
			System.out.println();
			System.out.println("Students age of 24");
			groupStudents.get(24)
			.forEach(Student -> System.out.println(Student.getName()));  */
			
			System.out.println();
			System.out.println("5.Total marks of all students");
			
			Double totalMarks =
			studentList
			.stream()
			.map(Student -> Student.getMark())
			.reduce(0.0, (subtotal , mark) -> subtotal + mark);
			System.out.println(totalMarks);
			
			System.out.println();
			System.out.println("6.Students whose name start with 'A'");
			
			System.out.println(
			studentList
			.stream()
			.filter(Student ->Student.getName() .startsWith("A"))	
			.findFirst()
			.map(Student -> Student.getName())
			.orElse("Not found")
			);
			
			System.out.println();
			System.out.println("7.Conerting all student names into uppercase ");
			
			studentList
			.stream()
			.map(Student -> Student.getName().toUpperCase())
			.forEach(name -> System.out.println(name));
			
			System.out.println();
			System.out.println("8.Students who all scored above 40 ");
			
			System.out.println(
			studentList
			.stream()
			.allMatch(Student -> Student.getMark() > 40 ));
			
			System.out.println();
			System.out.println("9.Whether Student who scored above 90");
			
			System.out.println(
			studentList
			.stream()
			.anyMatch(Student -> Student.getMark() > 90 ));
			
			System.out.println();
			System.out.println("10.Student who scored above 90");
			
			System.out.println(
			studentList
			.stream()
			.filter(Student -> Student.getMark() > 90)
			.map(Student -> Student.getName())
			.findFirst() ///it will print optional because it will get or not
			.get());   //this get will pull out of the box form optional 
			
		
	}

}
