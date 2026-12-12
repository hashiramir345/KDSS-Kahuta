package com.kdss.portal.ai;

import android.Manifest;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.kdss.portal.R;
import com.kdss.portal.SessionManager;
import com.kdss.portal.SchoolApi;
import java.util.*;

public final class AiChatActivity extends AppCompatActivity {
 private EditText messageInput;private LinearLayout chatContainer;private ScrollView chatScroll;private Button sendButton,voiceButton,newChat,historyButton;private TextView chatStatus;
 private AiChatManager manager;private VoiceManager voice;private SessionManager session;private String uid,chatId,pendingText,pendingRequest;private boolean busy;private int generation;
 private final ActivityResultLauncher<String> permission=registerForActivityResult(new ActivityResultContracts.RequestPermission(),granted->{if(granted&&valid())listen();else toast("Microphone permission is needed for voice input.");});
 @Override protected void onCreate(Bundle saved){super.onCreate(saved);session=new SessionManager(this);if(!session.isLoggedIn()){finish();return;}uid=session.getFirebaseUid();setContentView(R.layout.activity_ai_chat);messageInput=findViewById(R.id.messageInput);sendButton=findViewById(R.id.sendButton);voiceButton=findViewById(R.id.voiceButton);chatContainer=findViewById(R.id.chatContainer);chatScroll=findViewById(R.id.chatScroll);newChat=findViewById(R.id.newChatButton);historyButton=findViewById(R.id.historyButton);chatStatus=findViewById(R.id.chatStatus);
 ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.aiRoot),(v,i)->{androidx.core.graphics.Insets b=i.getInsets(WindowInsetsCompat.Type.systemBars()|WindowInsetsCompat.Type.ime()|WindowInsetsCompat.Type.displayCutout());v.setPadding(b.left,b.top,b.right,b.bottom);return i;});findViewById(R.id.chatBack).setOnClickListener(v->finish());manager=new AiChatManager();voice=new VoiceManager(this,messageInput);chatId=saved==null?getPreferences(MODE_PRIVATE).getString("active_"+uid,""):saved.getString("chatId","");if(chatId.isEmpty())chatId=UUID.randomUUID().toString();if(saved!=null)messageInput.setText(saved.getString("draft",""));
 sendButton.setOnClickListener(v->send());voiceButton.setOnClickListener(v->{if(busy)return;if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)permission.launch(Manifest.permission.RECORD_AUDIO);else listen();});newChat.setOnClickListener(v->{if(busy)return;chatId=UUID.randomUUID().toString();remember();chatContainer.removeAllViews();pendingText=null;pendingRequest=null;welcome();});historyButton.setOnClickListener(v->history());load();}
 private void listen(){voice.startListening(text->{if(valid())chatStatus.setText("Review the recognized text, then send.");});}
 private boolean valid(){return !isFinishing()&&!isDestroyed()&&session!=null&&session.isLoggedIn()&&uid.equals(session.getFirebaseUid());}
 @Override protected void onResume(){super.onResume();if(session!=null&&uid!=null&&!valid())finish();}
 @Override protected void onStop(){if(voice!=null)voice.cancel();super.onStop();}
 @Override protected void onDestroy(){if(voice!=null)voice.destroy();super.onDestroy();}
 @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putString("chatId",chatId);if(messageInput!=null)b.putString("draft",messageInput.getText().toString());}
 private void remember(){getPreferences(MODE_PRIVATE).edit().putString("active_"+uid,chatId).apply();}
 private void welcome(){bubble("Assalamu Alaikum! Ask about school notices, your authorized attendance, results or study resources. Please avoid sharing passwords or unnecessary personal details. General questions and recent general conversation may be processed by Gemini.",false);chatStatus.setText("30 requests per day · School assistant");}
 private void busy(boolean b){busy=b;sendButton.setEnabled(!b);voiceButton.setEnabled(!b);newChat.setEnabled(!b);historyButton.setEnabled(!b);}
 private void load(){if(!valid())return;int token=++generation;busy(true);chatStatus.setText("Loading conversation…");manager.history(chatId,new SchoolApi.Callback(){public void success(Map<String,Object> r){if(!valid()||token!=generation)return;busy(false);chatContainer.removeAllViews();List<Map<String,Object>> messages=SchoolApi.rows(r,"messages");if(messages.isEmpty())welcome();else{for(Map<String,Object> m:messages)bubble(SchoolApi.value(m,"text"),"user".equals(m.get("role")));chatStatus.setText("Conversation restored");}}public void error(String e){if(!valid()||token!=generation)return;busy(false);chatStatus.setText(e);}});}
 private void history(){if(busy||!valid())return;busy(true);manager.history(null,new SchoolApi.Callback(){public void success(Map<String,Object> r){if(!valid())return;busy(false);List<Map<String,Object>> rows=SchoolApi.rows(r,"chats");if(rows.isEmpty()){toast("No saved conversations");return;}String[] labels=new String[rows.size()];for(int i=0;i<labels.length;i++)labels[i]=SchoolApi.value(rows.get(i),"title")+" · "+(i+1);new android.app.AlertDialog.Builder(AiChatActivity.this).setTitle("Your conversations").setItems(labels,(d,i)->{chatId=SchoolApi.value(rows.get(i),"id");pendingText=null;pendingRequest=null;remember();load();}).setNegativeButton("Close",null).show();}public void error(String e){if(valid()){busy(false);toast(e);}}});}
 private void send(){if(busy||!valid())return;String q=messageInput.getText().toString().trim();if(q.isEmpty())return;boolean retry=q.equals(pendingText)&&pendingRequest!=null;String req=retry?pendingRequest:UUID.randomUUID().toString();pendingText=q;pendingRequest=req;busy(true);chatStatus.setText("Preparing answer…");messageInput.setText("");if(!retry)bubble(q,true);manager.sendMessage(q,chatId,req,new AiChatManager.ChatCallback(){public void onSuccess(String id,String answer){if(!valid())return;busy(false);chatId=id;remember();pendingText=null;pendingRequest=null;bubble(answer,false);chatStatus.setText("Response received");}public void onError(String error){if(!valid())return;busy(false);messageInput.setText(q);chatStatus.setText(error); // A new attempt is explicit; duplicate request IDs are never submitted twice on the server.
 pendingRequest=null;pendingText=null;}});}
 private int dp(float n){return (int)(getResources().getDisplayMetrics().density*n+.5f);}
 private void bubble(String text,boolean mine){TextView t=new TextView(this);t.setText(text);t.setTextSize(15);t.setTextColor(mine?0xffffffff:0xff171744);t.setPadding(dp(14),dp(12),dp(14),dp(12));t.setTextIsSelectable(true);t.setMaxWidth(Math.round(getResources().getDisplayMetrics().widthPixels*.84f));GradientDrawable bg=new GradientDrawable();bg.setColor(mine?0xff171744:0xffffffff);bg.setCornerRadius(dp(18));t.setBackground(bg);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2);p.gravity=mine?Gravity.END:Gravity.START;p.bottomMargin=dp(10);chatContainer.addView(t,p);chatScroll.post(()->chatScroll.fullScroll(ScrollView.FOCUS_DOWN));}
 private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
