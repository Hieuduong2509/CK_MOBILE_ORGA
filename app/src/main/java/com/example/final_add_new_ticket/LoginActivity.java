package com.example.final_add_new_ticket;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import com.example.final_add_new_ticket.Network.ApiClient;
import com.example.final_add_new_ticket.Network.ApiService;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    EditText edtUserName, edtPassword;
    Button btnLogin;
    CheckBox rememberCheck;
    ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edtUserName = findViewById(R.id.userName);
        edtPassword = findViewById(R.id.password);
        btnLogin = findViewById(R.id.btnLogin);
        rememberCheck = findViewById(R.id.remember);

        apiService = ApiClient.getApiService();

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String email = edtUserName.getText().toString().trim();
                String pass = edtPassword.getText().toString().trim();

                if (email.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "PLEASE ENTER FULL INFO", Toast.LENGTH_SHORT).show();
                    return;
                }

                loginUser(email, pass);
            }
        });
    }

    private void loginUser(String email, String password) {

        apiService.getAllUsers().enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(LoginActivity.this, "ERROR TO CONNECT INTERNET", Toast.LENGTH_SHORT).show();
                    return;
                }

                List<User> users = response.body().getUsers();

                for (User u : users) {
                    if (u.getEmail().equals(email)) {

                        if (!password.equals("123456")) {  // hoặc bạn có thể sửa
                            Toast.makeText(LoginActivity.this, "WRONG PASS!", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (!u.getRole().equalsIgnoreCase("organizer")) {
                            Toast.makeText(LoginActivity.this, "YOU NOT ORGANIZER!", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        Toast.makeText(LoginActivity.this, "LOGIN SUCCESS!", Toast.LENGTH_SHORT).show();
                        SharedPreferences prefs = getSharedPreferences("USER_DATA", MODE_PRIVATE);
                        prefs.edit().putString("USER_ID", u.getId()).apply();

                        Intent intent = new Intent(LoginActivity.this, OraginzerHome.class);
                        intent.putExtra("userId", u.getId());
                        startActivity(intent);
                        finish();
                        return;
                    }
                }

                Toast.makeText(LoginActivity.this, "Email không tồn tại!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Lỗi kết nối API", Toast.LENGTH_SHORT).show();
                Log.e("Login", "API error: " + t.getMessage());
            }
        });
    }
}
