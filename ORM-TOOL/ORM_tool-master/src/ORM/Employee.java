package ORM;

import annotations.Column;
import annotations.Id;
import annotations.Table;

@Table(name = "employee")
public class Employee {

	@Id
	private int id;

	@Column
	private String name;

	@Column
	private String role;

	public Employee() {
	}

	public Employee(String name, String role) {
		this.name = name;
		this.role = role;
	}

	public int getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getRole() {
		return role;
	}

	@Override
	public String toString() {
		return "Employee{id=" + id + ", name='" + name + "', role='" + role + "'}";
	}
}
