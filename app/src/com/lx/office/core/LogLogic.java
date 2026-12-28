package com.lx.office;
/** 8.0 日志层隔离:关键异常落文件格式中央一处。 */
final class LogLogic{private LogLogic(){}
 static String line(long at,String where,Throwable t){
  return at+" "+where+" "+(t==null?"?":t.getClass().getName())+" "+CoreLogic.errText(t)+"\n";}}
