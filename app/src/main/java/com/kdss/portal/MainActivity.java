package com.kdss.portal;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
public class MainActivity extends AppCompatActivity {
 @Override protected void onCreate(Bundle state){super.onCreate(state); setContentView(R.layout.activity_welcome);
  if(new SessionManager(this).isLoggedIn()){startActivity(new Intent(this,PortalActivity.class));finish();return;}
  findViewById(R.id.btnSignIn).setOnClickListener(v->startActivity(new Intent(this,LoginActivity.class)));
  findViewById(R.id.btnApplyAdmission).setOnClickListener(v->startActivity(new Intent(this,PortalActivity.class).putExtra("screen","admission").putExtra("publicAdmission",true)));
  findViewById(R.id.btnGeneralDashboard).setOnClickListener(v->startActivity(new Intent(this,PortalActivity.class)));
  androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content),(v,i)->{androidx.core.graphics.Insets bars=i.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return i;});
 }
}
