package com.kdss.portal;

import com.google.firebase.functions.FirebaseFunctions;
import com.google.firebase.functions.FirebaseFunctionsException;
import java.util.*;

/** All private school records are retrieved through server-authorized callable functions. */
public final class SchoolApi {
    private SchoolApi() {}
    public interface Callback { void success(Map<String,Object> value); void error(String message); }
    @SuppressWarnings("unchecked")
    public static void call(String name,Map<String,Object> args,Callback cb){
        FirebaseFunctions.getInstance("us-central1").getHttpsCallable(name).call(args)
            .addOnSuccessListener(result->{Object data=result.getData();if(data instanceof Map)cb.success((Map<String,Object>)data);else cb.error("Invalid school server response.");})
            .addOnFailureListener(e->{String message="Unable to reach the school service. Please retry.";
                if(e instanceof FirebaseFunctionsException){FirebaseFunctionsException f=(FirebaseFunctionsException)e;switch(f.getCode()){
                    case INVALID_ARGUMENT: case FAILED_PRECONDITION: case NOT_FOUND: case ALREADY_EXISTS: case RESOURCE_EXHAUSTED: case ABORTED: message=f.getMessage();break;
                    case PERMISSION_DENIED: message="Your account is not authorized for this information.";break;
                    case UNAUTHENTICATED: message="Session unavailable. Please sign in again.";break;
                    default:break;}}
                cb.error(message==null?"School service unavailable.":message);});
    }
    public static Map<String,Object> args(Object... pairs){Map<String,Object> m=new HashMap<>();for(int i=0;i<pairs.length;i+=2)m.put((String)pairs[i],pairs[i+1]);return m;}
    public static String value(Map<?,?> r,String k){Object v=r.get(k);return v==null?"":String.valueOf(v);}
    @SuppressWarnings("unchecked") public static List<Map<String,Object>> rows(Map<String,Object> response,String k){Object v=response.get(k);List<Map<String,Object>> out=new ArrayList<>();if(v instanceof List)for(Object r:(List<?>)v)if(r instanceof Map)out.add((Map<String,Object>)r);return out;}
}
