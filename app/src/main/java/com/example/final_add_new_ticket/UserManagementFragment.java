package com.example.final_add_new_ticket;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.final_add_new_ticket.Network.ApiClient;
import com.example.final_add_new_ticket.Network.ApiResponse;
import com.example.final_add_new_ticket.Network.ApiService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserManagementFragment extends Fragment {

    private RecyclerView recyclerUsers;
    private UserManagementAdapter adapter;
    private ArrayList<User> userList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_user_management, container, false);

        recyclerUsers = view.findViewById(R.id.recyclerUsers);
        View btnAddUser = view.findViewById(R.id.btnAddUser);

        adapter = new UserManagementAdapter(requireContext(), userList,
                new UserManagementAdapter.OnUserActionListener() {
                    @Override
                    public void onEdit(User user) {
                        showEditDialog(user);
                    }

                    @Override
                    public void onBan(User user) {
                        showBanConfirmation(user);
                    }
                });

        recyclerUsers.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerUsers.setAdapter(adapter);

        btnAddUser.setOnClickListener(v -> showCreateUserDialog());

        loadUsersFromApi();

        return view;
    }

    private void showCreateUserDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_edit_user, null);

        EditText edtName = dialogView.findViewById(R.id.edtUserName);
        EditText edtEmail = dialogView.findViewById(R.id.edtUserEmail);
        EditText edtPhone  = dialogView.findViewById(R.id.edtUserPhone);


        new AlertDialog.Builder(requireContext())
                .setTitle("Add New User")
                .setView(dialogView)
                .setPositiveButton("Create", (dialog, which) -> {
                    createUser(
                            edtName.getText().toString(),
                            edtEmail.getText().toString(),
                            edtPhone.getText().toString()
                    );
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    private void createUser(String name, String email, String phone) {

        User req = new User();
        req.setFull_name(name);
        req.setEmail(email);
        req.setPhone(phone);
        req.setRole("collaborator");  // luôn là collaborator
        req.setPassword("123456");

        ApiClient.getApiService().createUser(req)
                .enqueue(new Callback<ApiResponse<User>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                        if (!response.isSuccessful()) {
                            Toast.makeText(requireContext(), "Create failed!", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        Toast.makeText(requireContext(), "User created!", Toast.LENGTH_SHORT).show();
                        loadUsersFromApi();
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                        Toast.makeText(requireContext(), "API Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }




    private void loadUsersFromApi() {
        ApiClient.getApiService().getUsers().enqueue(new Callback<ApiResponse<List<User>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<User>>> call, Response<ApiResponse<List<User>>> response) {

                if (!response.isSuccessful()) {
                    Toast.makeText(requireContext(), "Load users failed!", Toast.LENGTH_SHORT).show();
                    return;
                }

                userList.clear();

                for (User u : response.body().getData()) {
                    if (u.getRole().equalsIgnoreCase("collaborator")) {
                        userList.add(u);
                    }
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Call<ApiResponse<List<User>>> call, Throwable t) {
                Toast.makeText(requireContext(), "API Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void showBanConfirmation(User user) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete User")
                .setMessage("Are you sure you want to delete " + user.getFull_name() + "?")
                .setPositiveButton("Yes, Delete", (dialog, which) -> deleteUser(user))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteUser(User user) {
        ApiService api = ApiClient.getApiService();

        api.deleteUser(user.getId()).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {

                if (!response.isSuccessful()) {
                    Toast.makeText(requireContext(), "Delete failed!", Toast.LENGTH_SHORT).show();
                    return;
                }

                userList.remove(user);
                adapter.notifyDataSetChanged();
                Toast.makeText(requireContext(), "Deleted!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                Log.e("DELETE_FAIL", t.getMessage());
                Toast.makeText(requireContext(), "API Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showEditDialog(User user) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_edit_user, null);

        EditText edtName = dialogView.findViewById(R.id.edtUserName);
        EditText edtEmail = dialogView.findViewById(R.id.edtUserEmail);
        EditText edtRole = dialogView.findViewById(R.id.edtUserRole);

        edtName.setText(user.getFull_name());
        edtEmail.setText(user.getEmail());
        edtRole.setText(user.getRole());

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit User")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {

                    user.setFull_name(edtName.getText().toString());
                    user.setEmail(edtEmail.getText().toString());
                    user.setRole(edtRole.getText().toString());

                    updateUser(user);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateUser(User user) {

        UserRequest req = new UserRequest(
                user.getFull_name(),
                user.getEmail(),
                user.getRole()
        );

        ApiService api = ApiClient.getApiService();

        api.updateUser(user.getId(), req).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {

                if (!response.isSuccessful()) {
                    try {
                        String error = response.errorBody().string();
                        Log.e("UPDATE_ERROR", error);
                    } catch (Exception e) { e.printStackTrace(); }

                    Toast.makeText(requireContext(), "Update failed!", Toast.LENGTH_SHORT).show();
                    return;
                }

                Toast.makeText(requireContext(), "Updated successfully!", Toast.LENGTH_SHORT).show();
                loadUsersFromApi();
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                Log.e("FAIL_UPDATE", "Error: " + t.toString());
                t.printStackTrace();
                Toast.makeText(requireContext(), "API Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
