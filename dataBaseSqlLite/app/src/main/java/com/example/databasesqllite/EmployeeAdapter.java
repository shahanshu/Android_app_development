package com.example.databasesqllite; // Use your actual package name

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
// Removed ImageButton import, TextView is already imported implicitly or via wildcard usually
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class EmployeeAdapter extends RecyclerView.Adapter<EmployeeAdapter.EmployeeViewHolder> {

    private List<Employee> employeeList;
    private Context context;
    private OnItemInteractionListener listener; // Listener for interactions

    // Interface for handling clicks
    public interface OnItemInteractionListener {
        void onDeleteClick(int position);
        void onEditClick(int position);
    }


    // Constructor accepting the listener
    public EmployeeAdapter(Context context, List<Employee> employeeList, OnItemInteractionListener listener) {
        this.context = context;
        this.employeeList = employeeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public EmployeeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.employee_list_item, parent, false);
        return new EmployeeViewHolder(itemView, listener); // Pass listener
    }

    @Override
    public void onBindViewHolder(@NonNull EmployeeViewHolder holder, int position) {
        Employee currentEmployee = employeeList.get(position);

        holder.tvName.setText(currentEmployee.getName());
        // Display serial without the "Serial: " prefix now, as it's on the same line
        holder.tvSerial.setText(currentEmployee.getSerial());

        String formattedSalary = String.format(Locale.getDefault(), "$%.2f", currentEmployee.getSalary());
        holder.tvSalary.setText(formattedSalary);
    }

    @Override
    public int getItemCount() {
        return employeeList == null ? 0 : employeeList.size();
    }

    public void updateData(List<Employee> newEmployeeList) {
        this.employeeList.clear();
        if (newEmployeeList != null) {
            this.employeeList.addAll(newEmployeeList);
        }
        notifyDataSetChanged();
    }

    public Employee getEmployeeAt(int position) {
        if (position >= 0 && position < employeeList.size()) {
            return employeeList.get(position);
        }
        return null;
    }


    // ViewHolder class updated for TextView actions
    public static class EmployeeViewHolder extends RecyclerView.ViewHolder {
        public TextView tvName, tvSerial, tvSalary;
        // Changed from ImageButton to TextView
        public TextView tvDeleteItem;
        public TextView tvEditItem;

        public EmployeeViewHolder(@NonNull View itemView, final OnItemInteractionListener listener) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvItemEmployeeName);
            tvSerial = itemView.findViewById(R.id.tvItemEmployeeSerial);
            tvSalary = itemView.findViewById(R.id.tvItemEmployeeSalary);
            // Find the new TextView IDs
            tvDeleteItem = itemView.findViewById(R.id.tvDeleteItem);
            tvEditItem = itemView.findViewById(R.id.tvEditItem);

            // Set listener for the delete TextView
            if (listener != null && tvDeleteItem != null) {
                tvDeleteItem.setOnClickListener(v -> { // Set listener on TextView
                    int position = getAdapterPosition();
                    // Ensure position is valid before calling listener
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onDeleteClick(position);
                    }
                });
            }

            // Set listener for the edit TextView
            if (listener != null && tvEditItem != null) {
                tvEditItem.setOnClickListener(v -> { // Set listener on TextView
                    int position = getAdapterPosition();
                    // Ensure position is valid before calling listener
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onEditClick(position);
                    }
                });
            }
        }
    }
}