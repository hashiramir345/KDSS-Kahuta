
package com.kdss.portal;

import android.app.Application;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.functions.FirebaseFunctions;
import com.kdss.portal.security.AppCheckManager;

public class KDSSApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        FirebaseApp.initializeApp(this);

        // Initialize Firebase App Check
        AppCheckManager.initialize(this);

        // Real Firebase Authentication
        FirebaseAuth.getInstance();

        // Real Cloud Firestore
        FirebaseFirestore.getInstance();

        // Real Firebase Cloud Functions
        FirebaseFunctions.getInstance("us-central1");

        // Clear Firebase authentication if no valid app session exists
        if (!new SessionManager(this).isLoggedIn()) {
            FirebaseAuth.getInstance().signOut();
        }
    }
}
