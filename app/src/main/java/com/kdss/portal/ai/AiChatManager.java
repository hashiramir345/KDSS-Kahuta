package com.kdss.portal.ai;
import com.kdss.portal.SchoolApi;
import java.util.Map;
public final class AiChatManager {
 public interface ChatCallback { void onSuccess(String chatId,String answer); void onError(String error); }
 public void sendMessage(String message,String chatId,String requestId,ChatCallback cb){SchoolApi.call("kdssChat",SchoolApi.args("message",message,"chatId",chatId,"requestId",requestId),new SchoolApi.Callback(){public void success(Map<String,Object> r){String id=SchoolApi.value(r,"chatId"),answer=SchoolApi.value(r,"answer");if(id.isEmpty()||answer.isEmpty())cb.onError("Invalid response. Please retry.");else cb.onSuccess(id,answer);}public void error(String e){cb.onError(e);}});}
 public void history(String id,SchoolApi.Callback cb){SchoolApi.call("kdssHistory",id==null?SchoolApi.args():SchoolApi.args("chatId",id),cb);}
}
