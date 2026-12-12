package com.kdss.portal;
import android.os.Bundle;import android.content.Intent;import androidx.appcompat.app.AppCompatActivity;
public class DashboardActivity extends AppCompatActivity { @Override public void onCreate(Bundle s){super.onCreate(s);startActivity(new Intent(this,PortalActivity.class));finish();} }
