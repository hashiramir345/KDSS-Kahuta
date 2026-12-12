
package com.kdss.portal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.functions.FirebaseFunctionsException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.functions.FirebaseFunctions;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private RadioGroup rgRole;
    private EditText etUserId;
    private EditText etPassword;
    private Button btnLogin;

    private FirebaseFunctions functions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        if (sessionManager.isLoggedIn()) {
            navigateToRolePortal();
            return;
        }

        setContentView(R.layout.activity_login);

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(android.R.id.content),
                (v, i) -> {
                    androidx.core.graphics.Insets b =
                            i.getInsets(
                                    androidx.core.view.WindowInsetsCompat.Type.systemBars()
                                            | androidx.core.view.WindowInsetsCompat.Type.ime()
                                            | androidx.core.view.WindowInsetsCompat.Type.displayCutout()
                            );
                    v.setPadding(b.left, b.top, b.right, b.bottom);
                    return i;
                }
        );

        rgRole = findViewById(R.id.rgRoleSelection);
        etUserId = findViewById(R.id.etLoginUserId);
        etPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLoginSubmit);

        functions = FirebaseFunctions.getInstance("us-central1");

        findViewById(R.id.btnPublicAdmission).setOnClickListener(v ->
                startActivity(
                        new Intent(this, PortalActivity.class)
                                .putExtra("screen", "admission")
                                .putExtra("publicAdmission", true)
                )
        );

        String preSelectedRole =
                getIntent().getStringExtra("selected_role");

        if (preSelectedRole != null) {
            if (preSelectedRole.equals(SessionManager.ROLE_PARENT)) {
                rgRole.check(R.id.rbParent);
            } else if (preSelectedRole.equals(SessionManager.ROLE_STUDENT)) {
                rgRole.check(R.id.rbStudent);
            } else if (preSelectedRole.equals(SessionManager.ROLE_TEACHER)) {
                rgRole.check(R.id.rbTeacher);
            } else if (preSelectedRole.equals(SessionManager.ROLE_ADMIN)) {
                rgRole.check(R.id.rbAdmin);
            }
        }

        etUserId.setHint("Campus ID");

        rgRole.setOnCheckedChangeListener((group, checkedId) ->
                etUserId.setHint("Campus ID")
        );

        btnLogin.setOnClickListener(v -> loginWithCampusId());
    }

    private void loginWithCampusId() {

        String selectedRole = getSelectedRole();
        FirebaseAuth.getInstance().signOut();
        String campusId = etUserId.getText().toString()
                .trim().toUpperCase();

        String password = etPassword.getText().toString();

        if (campusId.isEmpty() || password.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please enter Campus ID and Password.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (password.length() > 128) {
            Toast.makeText(
                    this,
                    "Invalid login details.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("Please wait...");


        Map<String, Object> data = new HashMap<>();
        data.put("campusId", campusId);
        data.put("password", password);


        functions.getHttpsCallable("loginWithCampusId")
                .call(data)
                .addOnCompleteListener(this, task -> {

                    if (!task.isSuccessful()) {
                        showLoginError(task.getException());
                        return;
                    }

                    Object result = task.getResult().getData();

                    if (!(result instanceof Map)) {
                        resetLoginButton();
                        showMessage("Invalid server response.");
                        return;
                    }

                    Map<?, ?> response = (Map<?, ?>) result;

                    String customToken =
                            String.valueOf(response.get("customToken"));

                    String backendRole =
                            String.valueOf(response.get("role"));

                    String userName =
                            String.valueOf(response.get("name"));

                    String sessionRole = convertRole(backendRole);

                    if (customToken.isEmpty()
                            || customToken.equals("null")
                            || sessionRole.isEmpty()
                            || !sessionRole.equals(selectedRole)) {

                        resetLoginButton();
                        showMessage("Account role does not match selection.");
                        return;
                    }

                    FirebaseAuth.getInstance()
                            .signInWithCustomToken(customToken)
                            .addOnCompleteListener(this, authTask -> {

                                if (!authTask.isSuccessful()) {
                                    resetLoginButton();
                                    showLoginError(authTask.getException());
                                    return;
                                }

                                com.google.firebase.auth.FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                                if(currentUser==null){resetLoginButton();showMessage("Authentication session unavailable.");return;}
                                String firebaseUid = currentUser.getUid();

                                sessionManager.saveFirebaseSession(
                                        sessionRole,
                                        firebaseUid,
                                        campusId,
                                        userName
                                );

                                showMessage("Welcome " + userName + "!");

                                navigateToRolePortal();
                            });
                });
    }

    private String convertRole(String role) {

        if (role == null) return "";

        switch (role.toLowerCase()) {
            case "student":
                return SessionManager.ROLE_STUDENT;

            case "teacher":
                return SessionManager.ROLE_TEACHER;

            case "parent":
                return SessionManager.ROLE_PARENT;

            case "admin":
                return SessionManager.ROLE_ADMIN;

            default:
                return "";
        }
    }

    private String getSelectedRole() {

        int checkedId = rgRole.getCheckedRadioButtonId();

        if (checkedId == R.id.rbStudent) {
            return SessionManager.ROLE_STUDENT;
        }

        if (checkedId == R.id.rbTeacher) {
            return SessionManager.ROLE_TEACHER;
        }

        if (checkedId == R.id.rbParent) {
            return SessionManager.ROLE_PARENT;
        }

        if (checkedId == R.id.rbAdmin) {
            return SessionManager.ROLE_ADMIN;
        }

        return "";
    }

    private void showLoginError(Exception exception) {

        resetLoginButton();

        if (exception != null) {

            android.util.Log.e(
                    "KDSS_LOGIN",
                    "Login error details:",
                    exception
            );

            if (exception instanceof FirebaseFunctionsException) {

                FirebaseFunctionsException e =
                        (FirebaseFunctionsException) exception;

                android.util.Log.e(
                        "KDSS_LOGIN",
                        "Function error code: " + e.getCode()
                );

                android.util.Log.e(
                        "KDSS_LOGIN",
                        "Function error details: " + e.getDetails()
                );

                android.util.Log.e(
                        "KDSS_LOGIN",
                        "Function error message: " + e.getMessage()
                );
            }
        }

        showMessage(
                exception != null && exception.getMessage() != null
                        ? exception.getMessage()
                        : "Login failed. Check your credentials and connection."
        );
    }

    private void resetLoginButton() {
        btnLogin.setEnabled(true);
        btnLogin.setText("Login");
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void navigateToRolePortal() {

        Intent intent = new Intent(this, PortalActivity.class);

        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
