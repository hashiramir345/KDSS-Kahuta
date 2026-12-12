package com.kdss.portal;
import android.app.Application;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.functions.FirebaseFunctions;
import com.kdss.portal.security.AppCheckManager;
public class KDSSApplication extends Application {
 @Override public void onCreate(){super.onCreate();
  // Legacy school data is not read by the new backend-connected screens; preserve it for authorized migration.
  FirebaseApp.initializeApp(this);AppCheckManager.initialize(this);
  String host=BuildConfig.EMULATOR_HOST;
  if(BuildConfig.DEBUG&&!host.isEmpty()){
   FirebaseAuth.getInstance().useEmulator(host,9099);
   FirebaseFirestore.getInstance().useEmulator(host,8080);
   FirebaseFunctions.getInstance("us-central1").useEmulator(host,5001);
  }
  if(!new SessionManager(this).isLoggedIn())FirebaseAuth.getInstance().signOut();
 }
}
