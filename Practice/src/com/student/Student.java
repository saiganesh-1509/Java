package com.student;

public class Student 
{
	private int id;
	private String name;
	private int age;
	private double 	mark;
	
	public Student(int id, String name, int age, double mark) {
		super();
		this.id = id;
		this.name = name;
		this.age = age;
		this.mark = mark;
	}

	public int getId() 
	{
		return id;
	}

	public String getName() 
	{
		return name;
	}

	public int getAge() 
	{
		return age;
	}

	public double getMark()
	{
		return mark;
	}

	@Override
	public String toString() 
	{
		return id + "" + name + "" + age + "" + mark ;
	}
	
}
