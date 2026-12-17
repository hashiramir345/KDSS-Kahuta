
package com.kdss.portal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private RadioGroup rgRole;
    private EditText etUserId;
    private EditText etPassword;
    private Button btnLogin;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        if (sessionManager.isLoggedIn()) {
            navigateToRolePortal();
            return;
        }

        setContentView(R.layout.activity_login);

        rgRole = findViewById(R.id.rgRoleSelection);
        etUserId = findViewById(R.id.etLoginUserId);
        etPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLoginSubmit);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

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

        String campusId = etUserId.getText().toString()
                .trim().toUpperCase();

        String password = etPassword.getText().toString();

        if (selectedRole.isEmpty()) {
            showMessage("Please select your account role.");
            return;
        }

        if (campusId.isEmpty() || password.isEmpty()) {
            showMessage("Please enter Campus ID and Password.");
            return;
        }

        if (password.length() > 128) {
            showMessage("Invalid login details.");
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("Please wait...");

        /*
         * This example uses a deterministic email alias.
         * Firebase Authentication accounts must be created
         * using this exact email format.
         */
  String email;

if (campusId.equalsIgnoreCase("KDSS-STU-0001")) {
    email = "test@example.com";
} else {
    resetLoginButton();
    showMessage("Campus ID not registered.");
    return;
}

        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (!task.isSuccessful()) {
                        showLoginError(task.getException());
                        return;
                    }

                    FirebaseUser user = auth.getCurrentUser();

                    if (user == null) {
                        resetLoginButton();
                        showMessage("Authentication session unavailable.");
                        return;
                    }

                    String uid = user.getUid();

                    db.collection("users")
                            .document(uid)
                            .get()
                            .addOnCompleteListener(this, profileTask -> {

                                if (!profileTask.isSuccessful()) {
                                    auth.signOut();
                                    showLoginError(profileTask.getException());
                                    return;
                                }

                                DocumentSnapshot document =
                                        profileTask.getResult();

                                if (document == null || !document.exists()) {
                                    auth.signOut();
                                    resetLoginButton();
                                    showMessage("User profile not found.");
                                    return;
                                }

                                String savedCampusId =
                                        document.getString("campusId");

                                String backendRole =
                                        document.getString("role");

                                String userName =
                                        document.getString("name");

                                Boolean active =
                                        document.getBoolean("active");

                                String sessionRole =
                                        convertRole(backendRole);

                                if (savedCampusId == null
                                        || !savedCampusId.equalsIgnoreCase(campusId)
                                        || !Boolean.TRUE.equals(active)
                                        || sessionRole.isEmpty()
                                        || !sessionRole.equals(selectedRole)) {

                                    auth.signOut();
                                    resetLoginButton();
                                    showMessage("Account details or selected role do not match.");
                                    return;
                                }

                                sessionManager.saveFirebaseSession(
                                        sessionRole,
                                        uid,
                                        campusId,
                                        userName != null ? userName : "KDSS User"
                                );

                                showMessage("Welcome "
                                        + (userName != null ? userName : "KDSS User")
                                        + "!");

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

        android.util.Log.e(
                "KDSS_LOGIN",
                "Login error:",
                exception
        );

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
