package com.learningnote.service;
import com.learningnote.domain.User;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;
import java.util.regex.*;

@Service
public class TemplateVariableResolver {
 private static final Set<String> ALLOWED=Set.of("conceptName","topicName","technologyName","currentDate","userName");
 private static final Pattern TOKEN=Pattern.compile("\\{\\{\\s*([A-Za-z][A-Za-z0-9]*)\\s*}}");
 public Result resolve(String source,Map<String,String> supplied,User user){
  if(source==null)return new Result(null,List.of());
  Map<String,String> values=new HashMap<>(); if(supplied!=null)values.putAll(supplied);
  values.put("currentDate",LocalDate.now().toString()); values.put("userName",user.getDisplayName());
  List<String>warnings=new ArrayList<>(); Matcher m=TOKEN.matcher(source); StringBuffer out=new StringBuffer();
  while(m.find()){String key=m.group(1);String value=ALLOWED.contains(key)?values.get(key):null;if(value==null){warnings.add("Unresolved variable: "+key);m.appendReplacement(out,Matcher.quoteReplacement(m.group()));}else m.appendReplacement(out,Matcher.quoteReplacement(value));}m.appendTail(out);return new Result(out.toString(),warnings);
 }
 public record Result(String value,List<String>warnings){}
}
