package ORM;

import java.lang.System.Logger;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import annotations.Column;
import annotations.Id;
import annotations.Table;

public class ExtrectFields<T> {

	private static final String URL = "jdbc:mysql://localhost:3306/employee";
	private static final String USER = "root";
	private static final String PASSWORD = "";

	public static <T> void save(T obj) throws Exception {

		Class<?> clazz = obj.getClass();

		String tableName = clazz.getAnnotation(Table.class).name();

		StringBuilder columns = new StringBuilder();
		StringBuilder values = new StringBuilder();
		List<Object> params = new ArrayList<>();

		for (Field field : clazz.getDeclaredFields()) {
			if (field.isAnnotationPresent(Column.class)) {
				field.setAccessible(true);
				Column col = field.getAnnotation(Column.class);
				String columnName = field.getName();
				columns.append(columnName).append(",");
				values.append("?").append(",");
				params.add(field.get(obj));
			}
		}

		columns.setLength(columns.length() - 1);
		values.setLength(values.length() - 1);

		String query = "insert into " + tableName + " (" + columns + ") values (" + values + ")";

		try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
				PreparedStatement ps = conn.prepareStatement(query)) {

			for (int i = 0; i < params.size(); i++) {
				ps.setObject(i + 1, params.get(i));
			}

			ps.executeUpdate();
		}
	}

	public static <T> T findById(Class<T> clazz, int idVal) throws Exception {

		String tableName = clazz.getAnnotation(Table.class).name();
		String idColumn = null;

		for (Field field : clazz.getDeclaredFields()) {
			if (field.isAnnotationPresent(Id.class)) {
				Id id = field.getAnnotation(Id.class);
				idColumn = field.getName();
				break;
			}
		}

		String query = "select * from " + tableName + " where" + idColumn + " = ?";

		try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
				PreparedStatement ps = conn.prepareStatement(query)) {

			ps.setInt(1, idVal);
			ResultSet rs = ps.executeQuery();

			T obj = clazz.getDeclaredConstructor().newInstance();

			for (Field field : clazz.getDeclaredFields()) {
				field.setAccessible(true);
				String columnName = null;

				if (field.isAnnotationPresent(Id.class)) {
					Id id = field.getAnnotation(Id.class);
					columnName = field.getName();
				}

				if (field.isAnnotationPresent(Column.class)) {
					Column col = field.getAnnotation(Column.class);
					columnName = field.getName();
				}

				if (columnName != null) {
					field.set(obj, rs.getObject(columnName));
				}
			}

			return obj;
		}
	}

	public static <T> List<T> findAll(Class<T> clazz) throws Exception {

		String tableName = clazz.getAnnotation(Table.class).name();
		String query = "select * from " + tableName;

		List<T> list = new ArrayList<>();

		try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
				PreparedStatement ps = conn.prepareStatement(query);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				T obj = clazz.getDeclaredConstructor().newInstance();

				for (Field field : clazz.getDeclaredFields()) {
					field.setAccessible(true);
					String columnName = null;

					if (field.isAnnotationPresent(Id.class)) {
						Id id = field.getAnnotation(Id.class);
						columnName = field.getName();
					}

					if (field.isAnnotationPresent(Column.class)) {
						Column col = field.getAnnotation(Column.class);
						columnName = field.getName();
					}

					if (columnName != null) {
						field.set(obj, rs.getObject(columnName));
					}
				}

				list.add(obj);
			}
		}

		return list;
	}

	public static <T> void deleteById(Class<T> clazz, int idVal) throws Exception {

		String tableName = clazz.getAnnotation(Table.class).name();
		String idColumn = null;

		for (Field field : clazz.getDeclaredFields()) {
			if (field.isAnnotationPresent(Id.class)) {
				Id id = field.getAnnotation(Id.class);
				idColumn = field.getName();
				break;
			}
		}

		String query = "delete from " + tableName + "where " + idColumn + " = ?";

		try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
				PreparedStatement ps = conn.prepareStatement(query)) {

			ps.setInt(1, idVal);
			ps.executeUpdate();
		}
	}

	public static <T> void createTable(Class<T> clazz) throws Exception {

		String tableName = clazz.getAnnotation(Table.class).name();
		StringBuilder sql = new StringBuilder("create table if not exists " + tableName + " (");

		for (Field field : clazz.getDeclaredFields()) {

			String columnName = null;

			if (field.isAnnotationPresent(Id.class)) {
				Id id = field.getAnnotation(Id.class);
				columnName = field.getName();
				sql.append(columnName).append(" int primary key auto_increment,");
				continue;
			}

			if (field.isAnnotationPresent(Column.class)) {
				Column col = field.getAnnotation(Column.class);
				columnName = field.getName();

				Class<?> type = field.getType();

				if (type == int.class || type == Integer.class) {
					sql.append(columnName).append("int,");
				} else if (type == double.class || type == Double.class) {
					sql.append(columnName).append(" double,");
				} else if (type == boolean.class || type == Boolean.class) {
					sql.append(columnName).append(" boolean,");
				} else {
					sql.append(columnName).append(" text,");
				}
			}
		}

		sql.setLength(sql.length() - 1);
		sql.append(")");

		try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
				PreparedStatement ps = conn.prepareStatement(sql.toString())) {

			ps.execute();
		}
		System.out.println("Success!!");
	}

	public static List<Employee> update(Employee obj, int id)
			throws IllegalArgumentException, IllegalAccessException, SQLException {
		Class<?> clazz = obj.getClass();
		List<Employee> list = new ArrayList<>();

		String tableName = clazz.getAnnotation(Table.class).name();
		StringBuilder toIn = new StringBuilder();

		Field[] fields = clazz.getDeclaredFields();
		String columnName;
		for (Field field : fields) {

			if (field.isAnnotationPresent(Column.class)) {
				field.setAccessible(true);

				columnName = field.getName();

				Object val = field.get(obj);
				System.out.println(columnName);
				toIn.append(columnName).append(" = ");
				toIn.append("'").append(val).append("'");
				toIn.append(", ");
			}

		}

		toIn.setLength(toIn.length() - 2);
		String query = "update " + tableName + " set " + toIn + " where id = " + id;

		System.out.println(query);

		Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
		PreparedStatement ps = conn.prepareStatement(query);

		ps.executeUpdate(query);

		System.out.println("Success!...");

		return list;
	}

	
}
