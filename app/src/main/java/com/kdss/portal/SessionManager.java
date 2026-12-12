package com.kdss.portal;
import android.content.Context;
import android.content.SharedPreferences;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
public class SessionManager {
 public static final String ROLE_STUDENT="Student",ROLE_TEACHER="Teacher",ROLE_PARENT="Parent",ROLE_ADMIN="Admin";
 private final SharedPreferences prefs; private final Context context;
 public SessionManager(Context c){context=c.getApplicationContext();prefs=context.getSharedPreferences("KDSSAuthV31",Context.MODE_PRIVATE);}
 public void saveFirebaseSession(String role,String uid,String campusId,String name){prefs.edit().putString("role",role).putString("uid",uid).putString("campusId",campusId).putString("name",name).apply();}
 public boolean isLoggedIn(){FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();return u!=null&&u.getUid().equals(getFirebaseUid())&&!getCampusId().isEmpty()&&!getUserRole().isEmpty();}
 public String getFirebaseUid(){return prefs.getString("uid","");}
 public String getCampusId(){return prefs.getString("campusId","");}
 public String getUserId(){return getCampusId();}
 public String getUserRole(){return prefs.getString("role","");}
 public String getUserName(){return prefs.getString("name","KDSS User");}
 public void logout(){String uid=getFirebaseUid();FirebaseAuth.getInstance().signOut();prefs.edit().clear().apply();if(!uid.isEmpty())context.getSharedPreferences("KDSS_CACHE_"+uid,Context.MODE_PRIVATE).edit().clear().apply();}
}
