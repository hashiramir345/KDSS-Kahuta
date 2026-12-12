package com.kdss.portal.security;
import android.content.Context;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;
public final class AppCheckManager {
 public static void initialize(Context context) { FirebaseAppCheck.getInstance().installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance()); }
}
