package com.lx.office;
import java.io.*;
import java.util.*;
import java.util.zip.*;

/** 4.8 PDF 导入真提取:此前 PDF 导入每页零盒子,设计只靠背景位图,
 *  保存/重开后设计与文字全失(大型设计文档 / large designed document 43 页导入只剩一页观感、字数不对)。
 *  本类纯 Java 无 Android 依赖,可桌面拿真实文件复现验收:
 *  按 Pages 树顺序逐页解析内容流,ToUnicode 解 CID 字形落成固定坐标
 *  文字盒(隐藏层 style bit16,设计由 PDF 背景呈现,不重叠双画),
 *  图片 XObject 原字节进 media 并落图片盒。坐标 1/100mm,字号 pt*10。 */
final class PdfTextTools {
    static String lastStats="";
    static final int HIDDEN=16, COVER=32;

    static final class Obj{ String dict=""; byte[] stream=null; }
    static final class Font{ Map<Integer,String> cmap=new HashMap<Integer,String>();
        boolean bold=false; int codeLen=2; }
    static final class Res{ Map<String,Integer> fonts=new HashMap<String,Integer>();
        Map<String,Integer> xobjs=new HashMap<String,Integer>(); }

    Map<Integer,Obj> objs=new HashMap<Integer,Obj>();
    Map<Integer,Font> fontCache=new HashMap<Integer,Font>();
    OfficeDual.Doc doc; int chars=0, images=0, runs=0;

    static OfficeDual.Doc parse(byte[] data,String name){
        try{ PdfTextTools t=new PdfTextTools(); return t.run(data,name); }
        catch(Exception e){ lastStats="PDF提取失败:"+e.getMessage(); return null; } }

    OfficeDual.Doc run(byte[] data,String name) throws Exception {
        scanObjects(data);
        if(objs.isEmpty())return null;
        List<Integer> pageIds=pageOrder();
        if(pageIds.isEmpty())return null;
        doc=new OfficeDual.Doc();
        doc.title=name==null?"PDF 文档":name.replaceAll("(?i)\\.pdf$","");
        doc.layoutLocked=true; doc.flowReflow=false; doc.layout="fixed-locked";
        doc.producer="LX Office (PDF 导入提取)";
        doc.pdfDesign=true;
        for(int pid:pageIds){
            Obj po=objs.get(pid);
            double[] mb=mediaBox(po,pageIds);
            OfficeDual.Page p=new OfficeDual.Page();
            p.w=(int)Math.round(mb[2]*2540.0/72.0); p.h=(int)Math.round(mb[3]*2540.0/72.0);
            doc.pages.add(p);
            Res res=resources(po);
            for(int cref:contentsRefs(po)){
                Obj co=objs.get(cref); if(co==null||co.stream==null)continue;
                exec(co.stream,res,p,mb[3],new double[]{1,0,0,1,0,0},0);
            }
        }
        lastStats=doc.pages.size()+"页/"+runs+"盒/"+chars+"字/"+images+"图";
        return doc;
    }

    void scanObjects(byte[] d){
        int n=d.length;
        for(int i=0;i<n-8;i++){
            if(i>0&&d[i-1]!='\n'&&d[i-1]!='\r')continue;
            int j=i; long num=0; boolean any=false;
            while(j<n&&d[j]>='0'&&d[j]<='9'){ num=num*10+(d[j]-'0'); j++; any=true; }
            if(!any||j>=n||d[j]!=' ')continue;
            int k=j+1; boolean gen=false;
            while(k<n&&d[k]>='0'&&d[k]<='9'){ k++; gen=true; }
            if(!gen||k+4>n||d[k]!=' '||d[k+1]!='o'||d[k+2]!='b'||d[k+3]!='j')continue;
            int start=k+4;
            int end=indexOf(d,"endobj".getBytes(),start);
            if(end<0)continue;
            Obj o=new Obj();
            int si=indexOf(d,"stream".getBytes(),start);
            if(si>=0&&si<end){
                o.dict=new String(d,start,si-start,java.nio.charset.Charset.forName("ISO-8859-1"));
                int ss=si+6;
                if(ss<n&&d[ss]=='\r')ss++;
                if(ss<n&&d[ss]=='\n')ss++;
                int se=lastIndexOf(d,"endstream".getBytes(),ss,end);
                if(se>ss){
                    byte[] raw=Arrays.copyOfRange(d,ss,se);
                    while(raw.length>0&&(raw[raw.length-1]=='\n'||raw[raw.length-1]=='\r'))
                        raw=Arrays.copyOf(raw,raw.length-1);
                    o.stream=o.dict.contains("FlateDecode")?inflate(raw):raw;
                }
            }else o.dict=new String(d,start,end-start,java.nio.charset.Charset.forName("ISO-8859-1"));
            objs.put((int)num,o);
            i=end+5;
        }
    }
    static int indexOf(byte[] d,byte[] pat,int from){
        outer:for(int i=from;i+pat.length<=d.length;i++){
            for(int j=0;j<pat.length;j++)if(d[i+j]!=pat[j])continue outer;
            return i; } return -1; }
    static int lastIndexOf(byte[] d,byte[] pat,int from,int to){
        outer:for(int i=Math.min(to,d.length)-pat.length;i>=from;i--){
            for(int j=0;j<pat.length;j++)if(d[i+j]!=pat[j])continue outer;
            return i; } return -1; }
    static byte[] inflate(byte[] raw){
        try{ Inflater inf=new Inflater(); inf.setInput(raw);
            ByteArrayOutputStream o=new ByteArrayOutputStream();
            byte[] buf=new byte[65536]; int m;
            while((m=inf.inflate(buf))>0)o.write(buf,0,m);
            inf.end(); return o.toByteArray();
        }catch(Exception e){ return raw; } }

    List<Integer> pageOrder(){
        int root=-1; int best=-1;
        for(Map.Entry<Integer,Obj> e:objs.entrySet()){
            String s=e.getValue().dict;
            if(s.contains("/Type /Pages")||s.contains("/Type/Pages")){
                int c=intAfter(s,"/Count"); if(c>best){best=c;root=e.getKey();} } }
        List<Integer> out=new ArrayList<Integer>();
        if(root>=0)walkKids(root,out,new HashSet<Integer>());
        if(out.isEmpty()){
            List<int[]> ps=new ArrayList<int[]>();
            for(Map.Entry<Integer,Obj> e:objs.entrySet()){
                String s=e.getValue().dict;
                if((s.contains("/Type /Page")||s.contains("/Type/Page"))
                        &&!s.contains("/Type /Pages")&&!s.contains("/Type/Pages"))
                    ps.add(new int[]{intAfter(s,"/StructParents"),e.getKey()}); }
            Collections.sort(ps,new Comparator<int[]>(){public int compare(int[] a,int[] b){
                return a[0]!=b[0]?a[0]-b[0]:a[1]-b[1]; }});
            for(int[] p:ps)out.add(p[1]);
        }
        return out;
    }
    void walkKids(int id,List<Integer> out,Set<Integer> seen){
        if(!seen.add(id))return;
        Obj o=objs.get(id); if(o==null)return;
        String s=o.dict;
        if((s.contains("/Type /Page")||s.contains("/Type/Page"))
                &&!s.contains("/Type /Pages")&&!s.contains("/Type/Pages")){
            out.add(id); return; }
        int ki=s.indexOf("/Kids"); if(ki<0)return;
        int lb=s.indexOf('[',ki), rb=s.indexOf(']',lb); if(lb<0||rb<0)return;
        for(int ref:refsIn(s.substring(lb,rb)))walkKids(ref,out,seen);
    }
    static List<Integer> refsIn(String s){
        List<Integer> out=new ArrayList<Integer>();
        java.util.regex.Matcher m=java.util.regex.Pattern.compile("(\\d+)\\s+\\d+\\s+R").matcher(s);
        while(m.find())out.add(Integer.parseInt(m.group(1)));
        return out; }
    static int intAfter(String s,String key){
        int i=s.indexOf(key); if(i<0)return -1;
        java.util.regex.Matcher m=java.util.regex.Pattern.compile("-?\\d+")
            .matcher(s.substring(i+key.length()));
        return m.find()?Integer.parseInt(m.group()):-1; }
    static int refAfter(String s,String key){
        int i=s.indexOf(key); if(i<0)return -1;
        java.util.regex.Matcher m=java.util.regex.Pattern.compile("(\\d+)\\s+\\d+\\s+R")
            .matcher(s.substring(i+key.length()));
        return m.find()?Integer.parseInt(m.group(1)):-1; }
    double[] mediaBox(Obj po,List<Integer> all){
        Obj cur=po; Set<Integer> seen=new HashSet<Integer>();
        while(cur!=null){
            int i=cur.dict.indexOf("/MediaBox");
            if(i>=0){
                java.util.regex.Matcher m=java.util.regex.Pattern
                    .compile("\\[\\s*([\\-0-9.]+)\\s+([\\-0-9.]+)\\s+([\\-0-9.]+)\\s+([\\-0-9.]+)")
                    .matcher(cur.dict.substring(i));
                if(m.find())return new double[]{0,0,
                    Double.parseDouble(m.group(3))-Double.parseDouble(m.group(1)),
                    Double.parseDouble(m.group(4))-Double.parseDouble(m.group(2))};
            }
            int par=refAfter(cur.dict,"/Parent");
            if(par<0||!seen.add(par))break;
            cur=objs.get(par);
        }
        return new double[]{0,0,595,842};
    }
    List<Integer> contentsRefs(Obj po){
        int i=po.dict.indexOf("/Contents"); if(i<0)return new ArrayList<Integer>();
        String tail=po.dict.substring(i+9);
        int lb=tail.indexOf('[');
        int firstRef=tail.indexOf(" R");
        if(lb>=0&&(firstRef<0||lb<firstRef)){
            int rb=tail.indexOf(']',lb);
            if(rb>lb)return refsIn(tail.substring(lb,rb));
        }
        int r=refAfter(po.dict,"/Contents");
        List<Integer> out=new ArrayList<Integer>(); if(r>=0)out.add(r); return out;
    }
    Res resources(Obj po){
        Res res=new Res(); Obj cur=po; Set<Integer> seen=new HashSet<Integer>();
        while(cur!=null){
            String s=cur.dict;
            String dict=s;
            int ri=s.indexOf("/Resources");
            if(ri>=0){
                java.util.regex.Matcher rm=java.util.regex.Pattern
                    .compile("^\\s*(\\d+)\\s+\\d+\\s+R")
                    .matcher(s.substring(ri+10));
                if(rm.find()&&objs.get(Integer.parseInt(rm.group(1)))!=null)
                    dict=objs.get(Integer.parseInt(rm.group(1))).dict;
            }
            fillRes(dict,"/Font",res.fonts);
            fillRes(dict,"/XObject",res.xobjs);
            int par=refAfter(s,"/Parent");
            if(par<0||!seen.add(par))break;
            cur=objs.get(par);
        }
        return res;
    }
    void fillRes(String dict,String key,Map<String,Integer> out){
        int i=dict.indexOf(key); if(i<0)return;
        // 4.8: /Font 625 0 R indirect dict (PDF/A 大型设计文档 / large designed document) as well as inline <<
        java.util.regex.Matcher rm=java.util.regex.Pattern
            .compile("^\\s*(\\d+)\\s+\\d+\\s+R").matcher(dict.substring(i+key.length()));
        if(rm.find()){
            Obj ro=objs.get(Integer.parseInt(rm.group(1)));
            if(ro!=null){
                java.util.regex.Matcher m=java.util.regex.Pattern
                    .compile("/([A-Za-z0-9_\\-\\.]+)\\s+(\\d+)\\s+\\d+\\s+R")
                    .matcher(ro.dict);
                while(m.find())if(!out.containsKey(m.group(1)))
                    out.put(m.group(1),Integer.parseInt(m.group(2)));
            }
            return;
        }
        int lb=dict.indexOf("<<",i); if(lb<0)return;
        int depth=0,end=-1;
        for(int j=lb;j+1<dict.length();j++){
            if(dict.charAt(j)=='<'&&dict.charAt(j+1)=='<'){depth++;j++;}
            else if(dict.charAt(j)=='>'&&dict.charAt(j+1)=='>'){depth--;j++;
                if(depth==0){end=j+1;break;}} }
        if(end<0)return;
        java.util.regex.Matcher m=java.util.regex.Pattern
            .compile("/([A-Za-z0-9_\\-\\.]+)\\s+(\\d+)\\s+\\d+\\s+R")
            .matcher(dict.substring(lb,end));
        while(m.find())if(!out.containsKey(m.group(1)))
            out.put(m.group(1),Integer.parseInt(m.group(2)));
    }
    Font font(int id){
        Font f=fontCache.get(id); if(f!=null)return f;
        f=new Font(); fontCache.put(id,f);
        Obj o=objs.get(id); if(o==null)return f;
        String bf=o.dict;
        f.bold=bf.contains("Bold")||bf.contains("Black")||bf.contains("Heavy");
        if(!bf.contains("Identity-H")&&!bf.contains("Type0"))f.codeLen=1;
        int tu=refAfter(o.dict,"/ToUnicode");
        Obj co=tu>=0?objs.get(tu):null;
        if(co!=null&&co.stream!=null){
            String cmap=new String(co.stream,java.nio.charset.Charset.forName("ISO-8859-1"));
            java.util.regex.Matcher m=java.util.regex.Pattern
                .compile("<([0-9A-Fa-f]+)>\\s*<([0-9A-Fa-f]+)>").matcher(cmap);
            // bfchar pairs and bfrange triples both start with src; parse sections
            parseCMap(cmap,f);
        }
        return f;
    }
    void parseCMap(String cmap,Font f){
        java.util.regex.Matcher sec=java.util.regex.Pattern
            .compile("begin(bfchar|bfrange)(.*?)end\\1",java.util.regex.Pattern.DOTALL)
            .matcher(cmap);
        while(sec.find()){
            String body=sec.group(2); boolean range=sec.group(1).equals("bfrange");
            List<String> toks=new ArrayList<String>();
            java.util.regex.Matcher tm=java.util.regex.Pattern
                .compile("<([0-9A-Fa-f]+)>|\\[([^\\]]*)\\]").matcher(body);
            while(tm.find())toks.add(tm.group(1)!=null?("<"+tm.group(1)+">"):("["+tm.group(2)+"]"));
            if(!range){
                for(int i=0;i+1<toks.size();i+=2)
                    f.cmap.put(hexInt(toks.get(i)),hexUtf16(toks.get(i+1)));
            }else{
                for(int i=0;i+2<toks.size();i+=3){
                    int lo=hexInt(toks.get(i)),hi=hexInt(toks.get(i+1));
                    String dst=toks.get(i+2);
                    if(dst.startsWith("[")){
                        java.util.regex.Matcher dm=java.util.regex.Pattern
                            .compile("<([0-9A-Fa-f]+)>").matcher(dst);
                        int c=lo;
                        while(dm.find()&&c<=hi)f.cmap.put(c++,hexUtf16("<"+dm.group(1)+">"));
                    }else{
                        String base=hexUtf16(dst);
                        for(int c=lo;c<=hi&&c-lo<65536;c++){
                            if(base.length()==1)f.cmap.put(c,String.valueOf((char)(base.charAt(0)+c-lo)));
                            else if(c==lo)f.cmap.put(c,base);
                        }
                    }
                }
            }
        }
    }
    static int hexInt(String t){
        String h=t.replaceAll("[<>]",""); if(h.length()==0)return 0;
        return (int)Long.parseLong(h,16); }
    static String hexUtf16(String t){
        String h=t.replaceAll("[<>]","");
        if(h.length()%2==1)h="0"+h;
        byte[] b=new byte[h.length()/2];
        for(int i=0;i<b.length;i++)b[i]=(byte)Integer.parseInt(h.substring(i*2,i*2+2),16);
        try{
            if(b.length>=2)return new String(b,"UTF-16BE");
            return new String(b,"ISO-8859-1");
        }catch(Exception e){ return ""; } }
    String decode(byte[] raw,Font f){
        StringBuilder sb=new StringBuilder();
        if(f!=null&&f.codeLen==2){
            for(int i=0;i+1<raw.length;i+=2){
                int code=((raw[i]&0xff)<<8)|(raw[i+1]&0xff);
                String s=f.cmap.get(code);
                if(s!=null)sb.append(s);
                else if(code>0&&code<128)sb.append((char)code);
            }
            if(raw.length%2==1&&f.cmap.isEmpty()){ /* odd tail ignored */ }
        }else{
            for(byte bb:raw){
                int code=bb&0xff;
                String s=f!=null?f.cmap.get(code):null;
                if(s!=null)sb.append(s);
                else if(code>=32)sb.append((char)code);
            }
        }
        return sb.toString();
    }

    // ---- content stream execution ----
    static final class Tok{ int kind; double num; String str; byte[] bytes; List<Tok> arr;
        Tok(int k){kind=k;} }
    static final int T_NUM=0,T_NAME=1,T_STR=2,T_ARR=3,T_OP=4;
    List<Tok> tokenize(byte[] c){
        List<Tok> out=new ArrayList<Tok>(); int i=0,n=c.length;
        while(i<n){
            byte b=c[i];
            if(b==' '||b=='\n'||b=='\r'||b=='\t'||b=='\f'||b==0){i++;continue;}
            if(b=='%'){ while(i<n&&c[i]!='\n')i++; continue; }
            if(b=='('){
                ByteArrayOutputStream o=new ByteArrayOutputStream(); i++; int depth=1;
                while(i<n&&depth>0){
                    byte ch=c[i++];
                    if(ch=='\\'&&i<n){
                        byte e=c[i++];
                        if(e=='n')o.write('\n'); else if(e=='r')o.write('\r');
                        else if(e=='t')o.write('\t'); else if(e=='b')o.write('\b');
                        else if(e=='f')o.write('\f');
                        else if(e>='0'&&e<='7'){
                            int v=e-'0';
                            for(int q=0;q<2&&i<n&&c[i]>='0'&&c[i]<='7';q++)
                                v=v*8+(c[i++]-'0');
                            o.write(v&0xff);
                        }else if(e=='\n'){}
                        else if(e=='\r'){ if(i<n&&c[i]=='\n')i++; }
                        else o.write(e);
                    }else if(ch=='('){depth++;o.write(ch);}
                    else if(ch==')'){depth--;if(depth>0)o.write(ch);}
                    else o.write(ch);
                }
                Tok t=new Tok(T_STR); t.bytes=o.toByteArray(); out.add(t); continue;
            }
            if(b=='<'&&i+1<n&&c[i+1]!='<'){
                int j=i+1; StringBuilder h=new StringBuilder();
                while(j<n&&c[j]!='>'){ if(!Character.isWhitespace((char)c[j]))h.append((char)c[j]); j++; }
                String hex=h.toString(); if(hex.length()%2==1)hex+="0";
                byte[] bytes=new byte[hex.length()/2];
                for(int q=0;q<bytes.length;q++)
                    bytes[q]=(byte)Integer.parseInt(hex.substring(q*2,q*2+2),16);
                Tok t=new Tok(T_STR); t.bytes=bytes; out.add(t); i=j+1; continue;
            }
            if(b=='<'&&i+1<n&&c[i+1]=='<'){ // inline dict: skip balanced
                int depth=0;
                while(i+1<n){ if(c[i]=='<'&&c[i+1]=='<'){depth++;i+=2;}
                    else if(c[i]=='>'&&c[i+1]=='>'){depth--;i+=2;if(depth==0)break;}
                    else i++; }
                Tok t=new Tok(T_NAME); t.str="<<dict>>"; out.add(t); continue;
            }
            if(b=='['){
                // find matching ] respecting strings
                int depth=1,j=i+1;
                while(j<n&&depth>0){
                    if(c[j]=='('){ j++; int pd=1;
                        while(j<n&&pd>0){ if(c[j]=='\\')j+=2;
                            else if(c[j]=='('){pd++;j++;}
                            else if(c[j]==')'){pd--;j++;}
                            else j++; }
                        continue; }
                    if(c[j]=='[')depth++; else if(c[j]==']')depth--;
                    j++; }
                Tok t=new Tok(T_ARR);
                t.arr=tokenize(Arrays.copyOfRange(c,i+1,Math.max(i+1,j-1)));
                out.add(t); i=j; continue;
            }
            if(b==']'||b=='>'){i++;continue;}
            int j=i;
            while(j<n&&!Character.isWhitespace((char)c[j])&&c[j]!='('&&c[j]!='['
                    &&c[j]!='<'&&c[j]!='/'&&c[j]!=']')j++;
            if(j==i){ // name
                j=i+1;
                while(j<n&&!Character.isWhitespace((char)c[j])&&c[j]!='('&&c[j]!='['
                        &&c[j]!='<'&&c[j]!='/'&&c[j]!=']'&&c[j]!='>')j++;
                Tok t=new Tok(T_NAME);
                t.str=new String(c,i+1,j-i-1,java.nio.charset.Charset.forName("ISO-8859-1"));
                out.add(t); i=j; continue;
            }
            String w=new String(c,i,j-i,java.nio.charset.Charset.forName("ISO-8859-1"));
            Tok t;
            try{ t=new Tok(T_NUM); t.num=Double.parseDouble(w); }
            catch(Exception e){ t=new Tok(T_OP); t.str=w; }
            out.add(t); i=j;
        }
        return out;
    }
    static double[] mul(double[] m,double[] n){ // apply m then n: n∘m
        return new double[]{
            m[0]*n[0]+m[1]*n[2], m[0]*n[1]+m[1]*n[3],
            m[2]*n[0]+m[3]*n[2], m[2]*n[1]+m[3]*n[3],
            m[4]*n[0]+m[5]*n[2]+n[4], m[4]*n[1]+m[5]*n[3]+n[5]}; }
    void exec(byte[] content,Res res,OfficeDual.Page page,double pageHPt,
              double[] ctm0,int depth){
        if(depth>6)return;
        double[] ctm=ctm0.clone();
        Deque<double[]> stack=new ArrayDeque<double[]>();
        List<Tok> ops=new ArrayList<Tok>();
        Font curFont=null; double fontSize=12;
        double[] tm={1,0,0,1,0,0}, tlm={1,0,0,1,0,0};
        double leading=0;
        for(Tok t:tokenize(content)){
            if(t.kind!=T_OP){ ops.add(t); continue; }
            String op=t.str;
            try{
            if(op.equals("q"))stack.push(ctm.clone());
            else if(op.equals("Q")){ if(!stack.isEmpty())ctm=stack.pop(); }
            else if(op.equals("cm")&&ops.size()>=6){
                double[] m=nums(ops,6); ctm=mul(m,ctm); }
            else if(op.equals("BT")){ tm=new double[]{1,0,0,1,0,0}; tlm=tm.clone(); }
            else if(op.equals("Tf")&&ops.size()>=2){
                Tok nm=ops.get(ops.size()-2), sz=ops.get(ops.size()-1);
                Integer fid=res.fonts.get(nm.str);
                curFont=fid!=null?font(fid):null;
                fontSize=sz.num;
            }
            else if(op.equals("Tm")&&ops.size()>=6){ tm=nums(ops,6); tlm=tm.clone(); }
            else if((op.equals("Td")||op.equals("TD"))&&ops.size()>=2){
                double tx=ops.get(ops.size()-2).num, ty=ops.get(ops.size()-1).num;
                if(op.equals("TD"))leading=-ty;
                tlm=mul(new double[]{1,0,0,1,tx,ty},tlm); tm=tlm.clone(); }
            else if(op.equals("TL")&&ops.size()>=1)leading=ops.get(ops.size()-1).num;
            else if(op.equals("T*")){
                tlm=mul(new double[]{1,0,0,1,0,-leading},tlm); tm=tlm.clone(); }
            else if(op.equals("Tj")||op.equals("'")||op.equals("\"")){
                Tok s=ops.get(ops.size()-1);
                if(s.kind==T_STR)show(s.bytes,0,curFont,fontSize,ctm,tm,page,pageHPt);
            }
            else if(op.equals("TJ")&&ops.size()>=1){
                Tok a=ops.get(ops.size()-1);
                if(a.kind==T_ARR){
                    ByteArrayOutputStream all=new ByteArrayOutputStream();
                    double adj=0;
                    for(Tok e:a.arr){
                        if(e.kind==T_STR)all.write(e.bytes,0,e.bytes.length);
                        else if(e.kind==T_NUM)adj+=-e.num/1000.0*fontSize;
                    }
                    show(all.toByteArray(),adj,curFont,fontSize,ctm,tm,page,pageHPt);
                }
            }
            else if(op.equals("Do")&&ops.size()>=1){
                Tok nm=ops.get(ops.size()-1);
                Integer xid=res.xobjs.get(nm.str);
                if(xid!=null)doXObject(xid,res,page,pageHPt,ctm,depth);
            }
            }catch(Exception e){ /* one bad op must not lose the page */ }
            ops.clear();
        }
    }
    static double[] nums(List<Tok> ops,int k){
        double[] m=new double[k];
        for(int i=0;i<k;i++)m[i]=ops.get(ops.size()-k+i).num;
        return m; }
    void show(byte[] raw,double adjPt,Font f,double fontSize,double[] ctm,double[] tm,
              OfficeDual.Page page,double pageHPt){
        String text=decode(raw,f);
        if(text.trim().length()==0)return;
        double[] m=mul(tm,ctm);
        double ox=m[4], oy=m[5];
        double scaleY=Math.sqrt(Math.abs(m[1]*m[1]+m[3]*m[3]));
        double eff=fontSize*(scaleY>0?scaleY:1);
        if(eff<=0)eff=10;
        double wPt=adjPt;
        for(int i=0;i<text.length();i++){
            char c=text.charAt(i);
            wPt+=eff*(c==' '?0.28:c<128?0.52:1.0);
        }
        double u=2540.0/72.0;
        OfficeDual.Box b=new OfficeDual.Box();
        b.x=clamp((int)Math.round(ox*u),0,page.w);
        b.y=clamp((int)Math.round((pageHPt-oy-eff*0.85)*u),0,page.h);
        b.w=Math.max(200,(int)Math.round(wPt*u));
        if(b.x+b.w>page.w)b.w=Math.max(200,page.w-b.x);
        b.h=Math.max(200,(int)Math.round(eff*1.35*u));
        b.text=text; b.kind=0;
        b.font=Math.max(40,(int)Math.round(eff*10));
        b.style=HIDDEN|((f!=null&&f.bold)?1:0);
        page.boxes.add(b); runs++; chars+=text.length();
    }
    static int clamp(int v,int lo,int hi){ return CoreLogic.clampI(v,lo,hi); }
    void doXObject(int xid,Res res,OfficeDual.Page page,double pageHPt,
                   double[] ctm,int depth){
        Obj o=objs.get(xid); if(o==null)return;
        if(o.dict.contains("/Subtype /Form")||o.dict.contains("/Subtype/Form")){
            Res sub=res;
            int rr=refAfter(o.dict,"/Resources");
            if(rr>=0&&objs.get(rr)!=null){
                sub=new Res(); sub.fonts.putAll(res.fonts); sub.xobjs.putAll(res.xobjs);
                fillRes(objs.get(rr).dict,"/Font",sub.fonts);
                fillRes(objs.get(rr).dict,"/XObject",sub.xobjs);
            }
            double[] m=ctm;
            int mi=o.dict.indexOf("/Matrix");
            if(mi>=0){
                java.util.regex.Matcher mm=java.util.regex.Pattern
                    .compile("\\[\\s*([\\-0-9.eE]+)\\s+([\\-0-9.eE]+)\\s+([\\-0-9.eE]+)\\s+([\\-0-9.eE]+)\\s+([\\-0-9.eE]+)\\s+([\\-0-9.eE]+)")
                    .matcher(o.dict.substring(mi));
                if(mm.find()){
                    double[] fm=new double[6];
                    for(int i=0;i<6;i++)fm[i]=Double.parseDouble(mm.group(i+1));
                    m=mul(fm,ctm);
                }
            }
            if(o.stream!=null)exec(o.stream,sub,page,pageHPt,m,depth+1);
            return;
        }
        if(!o.dict.contains("/Subtype /Image")&&!o.dict.contains("/Subtype/Image"))return;
        // unit square under CTM
        double[] c1=apply(ctm,0,0), c2=apply(ctm,1,1), c3=apply(ctm,0,1), c4=apply(ctm,1,0);
        double minX=Math.min(Math.min(c1[0],c2[0]),Math.min(c3[0],c4[0]));
        double maxX=Math.max(Math.max(c1[0],c2[0]),Math.max(c3[0],c4[0]));
        double minY=Math.min(Math.min(c1[1],c2[1]),Math.min(c3[1],c4[1]));
        double maxY=Math.max(Math.max(c1[1],c2[1]),Math.max(c3[1],c4[1]));
        double u=2540.0/72.0;
        String ref=extractImage(xid,o);
        OfficeDual.Box b=new OfficeDual.Box();
        b.x=clamp((int)Math.round(minX*u),0,page.w);
        b.y=clamp((int)Math.round((pageHPt-maxY)*u),0,page.h);
        b.w=Math.max(200,(int)Math.round((maxX-minX)*u));
        b.h=Math.max(200,(int)Math.round((maxY-minY)*u));
        b.kind=1; b.text="图片"; b.ref=ref==null?"":ref; b.style=HIDDEN; b.font=120;
        page.boxes.add(b); images++;
    }
    static double[] apply(double[] m,double x,double y){
        return new double[]{x*m[0]+y*m[2]+m[4], x*m[1]+y*m[3]+m[5]}; }
    String extractImage(int xid,Obj o){
        String key="media/pdf-img-"+xid;
        for(String k:doc.media.keySet())if(k.startsWith(key+"."))return k;
        if(o.stream==null)return null;
        byte[] data=null; String ext=null;
        if(o.dict.contains("DCTDecode")){ data=o.stream; ext="jpg"; }
        else if(o.dict.contains("FlateDecode")||!o.dict.contains("/Filter")){
            int w=intAfter(o.dict,"/Width"), h=intAfter(o.dict,"/Height");
            int bpc=intAfter(o.dict,"/BitsPerComponent"); if(bpc<0)bpc=8;
            int comp=o.dict.contains("DeviceGray")?1:o.dict.contains("DeviceCMYK")?4:3;
            if(w>0&&h>0&&bpc==8&&comp<=3){
                data=pngEncode(o.stream,w,h,comp); ext="png";
            }
        }
        if(data==null)return null;
        String ref=key+"."+ext;
        doc.media.put(ref,data);
        doc.media.put(ref.substring(ref.lastIndexOf('/')+1),data);
        return ref;
    }
    static byte[] pngEncode(byte[] px,int w,int h,int comp){
        try{
            int stride=w*comp;
            if(px.length<stride*h)return null;
            ByteArrayOutputStream raw=new ByteArrayOutputStream();
            for(int y=0;y<h;y++){ raw.write(0); raw.write(px,y*stride,stride); }
            Deflater def=new Deflater(6); def.setInput(raw.toByteArray()); def.finish();
            ByteArrayOutputStream compOut=new ByteArrayOutputStream();
            byte[] buf=new byte[65536]; int m;
            while((m=def.deflate(buf))>0)compOut.write(buf,0,m);
            def.end();
            ByteArrayOutputStream png=new ByteArrayOutputStream();
            png.write(new byte[]{(byte)137,80,78,71,13,10,26,10});
            ByteArrayOutputStream ihdr=new ByteArrayOutputStream();
            writeInt(ihdr,w); writeInt(ihdr,h);
            ihdr.write(8); ihdr.write(comp==1?0:2); ihdr.write(0); ihdr.write(0); ihdr.write(0);
            writeChunk(png,"IHDR",ihdr.toByteArray());
            writeChunk(png,"IDAT",compOut.toByteArray());
            writeChunk(png,"IEND",new byte[0]);
            return png.toByteArray();
        }catch(Exception e){ return null; }
    }
    static void writeInt(OutputStream o,int v) throws Exception {
        o.write((v>>>24)&0xff); o.write((v>>>16)&0xff); o.write((v>>>8)&0xff); o.write(v&0xff); }
    static void writeChunk(ByteArrayOutputStream png,String type,byte[] data) throws Exception {
        writeInt(png,data.length);
        byte[] tb=type.getBytes("ISO-8859-1");
        png.write(tb); png.write(data);
        CRC32 crc=new CRC32(); crc.update(tb); crc.update(data);
        writeInt(png,(int)crc.getValue()); }
}
