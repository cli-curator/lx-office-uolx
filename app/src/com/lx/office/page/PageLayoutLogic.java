package com.lx.office;
/** 8.0 手机/平板两档布局中央判定。widthDp<600手机竖屏。 */
final class PageLayoutLogic{private PageLayoutLogic(){}
 static boolean narrow(int widthDp){return widthDp<600;}
 static int sidebarDp(int widthDp){return narrow(widthDp)?72:(widthDp>900?210:150);}
 static int statsCols(int widthDp){return narrow(widthDp)?2:4;}
 static int tabPadDp(int widthDp){return narrow(widthDp)?7:14;}
 static boolean showTitle(int widthDp){return !narrow(widthDp);}}
