package com.example.databasesqllite; // Use your actual package name

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor; // Needed for reading data
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

import java.util.ArrayList; // Needed for the list
import java.util.List;      // Needed for the list interface

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";

    // Database Info
    private static final String DATABASE_NAME = "employeeManager.db";
    private static final int DATABASE_VERSION = 1;

    // Table Name
    public static final String TABLE_EMPLOYEES = "employees";

    // Employees Table Columns
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_SERIAL = "serial";
    public static final String COLUMN_SALARY = "salary";

    // SQL query to create the employees table
    private static final String CREATE_TABLE_EMPLOYEES =
            "CREATE TABLE " + TABLE_EMPLOYEES + "(" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_NAME + " TEXT NOT NULL," +
                    COLUMN_SERIAL + " TEXT," +
                    COLUMN_SALARY + " REAL" +
                    ")";

    // Constructor
    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.i(TAG, "Creating database table: " + TABLE_EMPLOYEES);
        db.execSQL(CREATE_TABLE_EMPLOYEES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "Upgrading database from version " + oldVersion + " to " + newVersion);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EMPLOYEES);
        onCreate(db);
    }

    // --- CRUD Methods ---

    /**
     * Adds a new employee record to the database.
     * @param employee The Employee object containing the data to add.
     * @return the row ID of the newly inserted row, or -1 if an error occurred.
     */
    public long addEmployee(Employee employee) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, employee.getName());
        values.put(COLUMN_SERIAL, employee.getSerial());
        values.put(COLUMN_SALARY, employee.getSalary());

        long id = -1;
        try {
            id = db.insert(TABLE_EMPLOYEES, null, values);
            Log.i(TAG, "Inserted employee with ID: " + id);
        } catch (Exception e) {
            Log.e(TAG, "Error inserting employee: " + e.getMessage());
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return id;
    }

    /**
     * Retrieves all employee records from the database.
     * @return a List of Employee objects.
     */
    public List<Employee> getAllEmployees() {
        List<Employee> employeeList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase(); // Use readable database
        Cursor cursor = null; // Initialize cursor to null

        // Define which columns to retrieve
        String[] projection = {
                COLUMN_ID,
                COLUMN_NAME,
                COLUMN_SERIAL,
                COLUMN_SALARY
        };

        try {
            // Query the database
            // SELECT _id, name, serial, salary FROM employees ORDER BY name ASC
            cursor = db.query(
                    TABLE_EMPLOYEES,    // The table to query
                    projection,         // The columns to return
                    null,               // The columns for the WHERE clause (null means all rows)
                    null,               // The values for the WHERE clause
                    null,               // Don't group the rows
                    null,               // Don't filter by row groups
                    COLUMN_NAME + " ASC" // The sort order (Ascending by name)
            );

            // Check if cursor is valid and contains data
            if (cursor != null && cursor.moveToFirst()) {
                // Loop through the cursor rows
                do {
                    // Get column data using getColumnIndexOrThrow for safety
                    long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                    String serial = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SERIAL));
                    double salary = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_SALARY));

                    // Create Employee object and add to list
                    Employee employee = new Employee(id, name, serial, salary);
                    employeeList.add(employee);
                } while (cursor.moveToNext()); // Move to the next row
            } else {
                Log.d(TAG, "getAllEmployees: No employees found in database.");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error while trying to get employees from database", e);
        } finally {
            // Always close the cursor and database
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }

        Log.d(TAG, "getAllEmployees: Returning " + employeeList.size() + " employees.");
        return employeeList; // Return the list (might be empty)
    }

    /**
     * Deletes an employee record from the database by ID.
     * @param id The ID of the employee to delete.
     * @return the number of rows affected if a whereClause is passed in, 0 otherwise.
     *         To remove all rows and get a count pass "1" as the whereClause.
     */
    public int deleteEmployee(long id) {
        SQLiteDatabase db = this.getWritableDatabase(); // Need writable access to delete
        int rowsAffected = 0;

        try {
            // Define 'where' part of query.
            String selection = COLUMN_ID + " = ?";
            // Specify arguments in placeholder order.
            String[] selectionArgs = { String.valueOf(id) };
            // Issue SQL statement.
            rowsAffected = db.delete(TABLE_EMPLOYEES, selection, selectionArgs);
            Log.i(TAG, "Deleted employee with ID: " + id + ". Rows affected: " + rowsAffected);
        } catch (Exception e) {
            Log.e(TAG, "Error deleting employee with ID: " + id, e);
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return rowsAffected; // Returns the number of rows deleted (should be 1 or 0)
    }
    /**
     * Updates an existing employee record in the database.
     * @param employee The Employee object containing the updated data (must include the correct ID).
     * @return the number of rows affected. Should be 1 if update was successful, 0 otherwise.
     */
    public int updateEmployee(Employee employee) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, employee.getName());
        values.put(COLUMN_SERIAL, employee.getSerial());
        values.put(COLUMN_SALARY, employee.getSalary());

        int rowsAffected = 0;
        try {
            // Define 'where' part of query based on ID.
            String selection = COLUMN_ID + " = ?";
            // Specify arguments in placeholder order.
            String[] selectionArgs = { String.valueOf(employee.getId()) };

            // Issue SQL statement to update the row.
            rowsAffected = db.update(TABLE_EMPLOYEES, values, selection, selectionArgs);
            Log.i(TAG, "Updated employee with ID: " + employee.getId() + ". Rows affected: " + rowsAffected);
        } catch (Exception e) {
            Log.e(TAG, "Error updating employee with ID: " + employee.getId(), e);
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return rowsAffected; // Returns the number of rows updated (should be 1 or 0)
    }
    // public int updateEmployee(...) { ... } // Placeholder
    // public void deleteEmployee(...) { ... } // Placeholder
    // --- End of CRUD Methods ---

}
