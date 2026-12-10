package kr.memorynotes;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.*;
final class AnswerNumber {
 static final Pattern MARK=Pattern.compile("(?:^|[\\s\\[（(])(?:정\\s*답|답)\\s*[:：.·\\]）)]?\\s*([1-4])(?:\\s*번)?\\s*[\\]）)]?\\s*$");
 static String normalize(String s){String[] sets={"①②③④","❶❷❸❹","⑴⑵⑶⑷","➀➁➂➃","➊➋➌➍","⓵⓶⓷⓸","㈠㈡㈢㈣"};for(String set:sets)for(int i=0;i<4;i++)s=s.replace(set.charAt(i),(char)('1'+i));return Normalizer.normalize(s,Normalizer.Form.NFKC).replaceAll("[\\u200B-\\u200D\\uFEFF]","");}
 static int parse(String text,boolean selected){if(text==null)return 0;String normalized=normalize(text);Set<Integer> found=new HashSet<>();for(String line:normalized.split("\\r?\\n")){Matcher m=MARK.matcher(line.trim());if(m.find())found.add(Integer.parseInt(m.group(1)));}if(found.size()>1)return 0;if(found.size()==1)return found.iterator().next();if(!selected)return 0;String s=normalized.replaceAll("\\s+","");Matcher m=Pattern.compile("^(?:(?:정답|답)[:.·]?)?\\(?([1-4])\\)?(?:번)?$").matcher(s);return m.matches()?Integer.parseInt(m.group(1)):0;}
}
