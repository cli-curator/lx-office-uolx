package com.lx.office;
import java.util.*;
import java.util.regex.*;

/** 代码视图核心(纯 Java,桌面可测):manifest.json / document IR JSON / _rels/.rels
 *  查看与编辑。保存时全量校验,sha256 一律重算——手改的哈希值不采信。
 *  平常人用不到,程序员改文件内部结构用。 */
final class CodeTools {
    static final String DEFAULT_RELS = // UOTX 1.3(无XML):只登记 document.fb
        "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
        + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">\n"
        + "  <Relationship Id=\"rId1\" Type=\"urn:weif:10003-1:document\" Target=\"uotx/document.fb\"/>\n"
        + "</Relationships>\n";
    static final String DEFAULT_RELS_XML = // UOTX/X 1.3(XML元素):三件全登记
        "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
        + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">\n"
        + "  <Relationship Id=\"rId1\" Type=\"urn:weif:10003-1:document\" Target=\"uotx/document.fb\"/>\n"
        + "  <Relationship Id=\"rId2\" Type=\"urn:weif:10003-1:document-xml\" Target=\"uotx/document.xml\"/>\n"
        + "  <Relationship Id=\"rId3\" Type=\"urn:weif:10003-1:public-res\" Target=\"uotx/PublicRes.xml\"/>\n"
        + "</Relationships>\n";

    // ---------- IR <-> JSON ----------
    static String irToJson(OfficeDual.Doc doc) {
        Map<String,Object> root = new LinkedHashMap<String,Object>();
        root.put("format", "UOTX-IR");
        root.put("units", "1/100mm; font=pt*10");
        root.put("title", doc.title); root.put("ppi",(double)doc.ppi); root.put("cmykMode",doc.cmykMode); root.put("branch",doc.branch);
        List<Object> pages = new ArrayList<Object>();
        for (OfficeDual.Page p : doc.pages) {
            Map<String,Object> pg = new LinkedHashMap<String,Object>();
            pg.put("w", (double)p.w); pg.put("h", (double)p.h);
            List<Object> boxes = new ArrayList<Object>();
            for (OfficeDual.Box b : p.boxes) {
                Map<String,Object> bx = new LinkedHashMap<String,Object>();
                bx.put("x", (double)b.x); bx.put("y", (double)b.y);
                bx.put("w", (double)b.w); bx.put("h", (double)b.h);
                bx.put("kind", (double)b.kind); bx.put("style", (double)b.style);
                bx.put("font", (double)b.font);
                bx.put("text", b.text == null ? "" : b.text);
                if (b.ref != null && b.ref.length() > 0) bx.put("ref", b.ref);
                boxes.add(bx);
            }
            pg.put("boxes", boxes); pages.add(pg);
        }
        root.put("pages", pages);
        return pretty(root, 0) + "\n";
    }
    static OfficeDual.Doc irFromJson(String s) throws Exception {
        Object v = new Json(s).parse();
        Map<String,Object> root = asObj(v, "IR 根");
        OfficeDual.Doc doc = new OfficeDual.Doc();
        doc.title = str(root, "title", "未命名文档"); doc.ppi=OfficeDual.clampPpi((int)num(root,"ppi",300)); doc.cmykMode=Boolean.TRUE.equals(root.get("cmykMode")); doc.branch=str(root,"branch",doc.branch);
        List<Object> pages = asArr(root.get("pages"), "pages");
        if (pages.isEmpty() || pages.size() > 2000) throw new Exception("IR pages 数量不合理: " + pages.size());
        for (Object pv : pages) {
            Map<String,Object> pg = asObj(pv, "page");
            OfficeDual.Page p = new OfficeDual.Page();
            p.w = clampInt(num(pg, "w", 21000), 1000, 200000, "page.w");
            p.h = clampInt(num(pg, "h", 29700), 1000, 200000, "page.h");
            Object bv = pg.get("boxes");
            List<Object> boxes = bv == null ? new ArrayList<Object>() : asArr(bv, "boxes");
            if (boxes.size() > 20000) throw new Exception("单页盒子过多: " + boxes.size());
            for (Object x : boxes) {
                Map<String,Object> bx = asObj(x, "box");
                OfficeDual.Box b = new OfficeDual.Box();
                b.x = clampInt(num(bx, "x", 0), -p.w, p.w * 2, "box.x");
                b.y = clampInt(num(bx, "y", 0), -p.h, p.h * 2, "box.y");
                b.w = clampInt(num(bx, "w", 1000), 1, p.w * 2, "box.w");
                b.h = clampInt(num(bx, "h", 1000), 1, p.h * 2, "box.h");
                b.kind = clampInt(num(bx, "kind", 0), 0, 255, "box.kind");
                b.style = clampInt(num(bx, "style", 0), 0, 255, "box.style");
                b.font = clampInt(num(bx, "font", 120), 10, 2000, "box.font");
                b.text = str(bx, "text", "");
                b.ref = str(bx, "ref", "");
                p.boxes.add(b);
            }
            doc.pages.add(p);
        }
        return doc;
    }

    // ---------- manifest ----------
    /** 按当前 doc 生成 manifest(Pretty),sha256 为 parts 实测重算值。 */
    static String manifestJson(OfficeDual.Doc doc) {
        boolean xml = UotxTools.isXmlBranch(doc.branch);
        byte[] fb = OfficeDual.buildFb(doc);
        Map<String,byte[]> parts = UotxTools.opcParts(fb, "", doc.relsXml, xml);
        parts.putAll(doc.media); parts.putAll(doc.fontParts);
        if (xml) {
            parts.put("uotx/document.xml", OfdTools.documentXml(doc).getBytes(UotxTools.UTF8));
            parts.put("uotx/PublicRes.xml", OfdTools.publicResXml(doc,"../media").getBytes(UotxTools.UTF8));
        } else { parts.remove("uotx/document.xml"); parts.remove("uotx/PublicRes.xml"); }
        Map<String,Object> root = new LinkedHashMap<String,Object>();
        root.put("format", "UOTX");
        root.put("formatVersion", "1.5");
        root.put("weif", "10031-1(1.5)");
        root.put("branch", UotxTools.branchName(xml));
        root.put("branchDesignation", UotxTools.branchDesignation(xml)); // 5.7 编号统一
        root.put("xmlElements", Boolean.valueOf(xml));
        if (xml) {
            root.put("xmlReference", "uotx/document.xml");
            root.put("xmlPublicRes", "uotx/PublicRes.xml");
        }
        root.put("producer", doc.producer);
        root.put("mode", doc.readOnly ? "sealed" : "edited");
        root.put("layout", doc.layout);
        root.put("layoutLock", doc.layoutLocked);
        root.put("flowReflow", doc.flowReflow);
        root.put("layoutDigest", OfficeDual.layoutDigest(doc));
        root.put("renderPpi", Integer.valueOf(OfficeDual.clampPpi(doc.ppi))); // 6.6
        root.put("fontFamily", doc.fontFamily);
        root.put("embeddedFont", Boolean.TRUE);
        if (doc.readOnly) { root.put("readOnly", Boolean.TRUE); root.put("sealHash", doc.sealHash); }
        Map<String,Object> sha = new LinkedHashMap<String,Object>();
        for (Map.Entry<String,byte[]> e : parts.entrySet())
            if (!e.getKey().equals("META-INF/manifest.json"))
                sha.put(e.getKey(), UotxTools.sha256(e.getValue()));
        root.put("sha256", sha);
        return pretty(root, 0) + "\n";
    }
    /** 校验并把可编辑字段写回 doc;sha256 段只验形状,保存时重算不采信手改值。 */
    static void applyManifest(String s, OfficeDual.Doc doc) throws Exception {
        Map<String,Object> root = asObj(new Json(s).parse(), "manifest 根");
        if (!"UOTX".equals(str(root, "format", ""))) throw new Exception("manifest format 必须是 UOTX");
        String fv = str(root, "formatVersion", "");
        if (fv.length() > 0 && !fv.matches("[0-9]+\\.[0-9]+")) throw new Exception("manifest formatVersion 必须是 x.y(现行 1.3)");
        Object rp = root.get("renderPpi"); // 6.6 PPI 72-600,越界夹取不拒
        if (rp instanceof Number) doc.ppi = OfficeDual.clampPpi(((Number)rp).intValue());
        // 5.6 分支:branch 与 xmlElements 必须对应(UOTX=false,UOTX/X=true)
        String branch = str(root, "branch", "");
        Object xe = root.get("xmlElements");
        if (xe != null && !(xe instanceof Boolean))
            throw new Exception("manifest xmlElements 必须是 true/false");
        if (branch.length() > 0) {
            if (!UotxTools.BRANCH_UOTX.equals(branch) && !UotxTools.BRANCH_UOTXX.equals(branch))
                throw new Exception("manifest branch 必须是 UOTX 或 UOTX/X");
            boolean xml = UotxTools.isXmlBranch(branch);
            if (xe != null && ((Boolean)xe).booleanValue() != xml)
                throw new Exception("manifest branch 与 xmlElements 不对应(UOTX=false,UOTX/X=true)");
            doc.branch = branch; doc.formatVersion = fv.length() > 0 ? fv : "1.5";
        } else if (xe != null) {
            doc.branch = UotxTools.branchName(((Boolean)xe).booleanValue());
        }
        // 5.7 编号统一:branchDesignation 存在时须与分支对应(UOTX=10003-2 (1.3),
        // UOTX/X=UOTP/X=10003-5);只写编号没写 branch 时按编号判分支。
        String bdes = str(root, "branchDesignation", "");
        if (bdes.length() > 0) {
            boolean desXml;
            if ("10003-5".equals(bdes)) desXml = true; // 旧1.3沿革
            else if ("10003-2 (1.3)".equals(bdes)) desXml = false;
            else if ("10031-3".equals(bdes)) desXml = true;
            else if ("10031-1 (1.5)".equals(bdes)) desXml = "UOTX/X".equals(branch);
            else throw new Exception("manifest branchDesignation 必须是 10031-1 (1.5)主场或10031-3 UOTX/X(旧10003-2/10003-5兼容)");
            if (branch.length() > 0 || xe != null) {
                if (UotxTools.isXmlBranch(doc.branch) != desXml)
                    throw new Exception("manifest branchDesignation 与 branch/xmlElements 编号不对应(UOTX=10003-2 (1.3),UOTX/X=UOTP/X=10003-5)");
            } else {
                doc.branch = UotxTools.branchName(desXml);
                if (doc.formatVersion == null || doc.formatVersion.length() == 0)
                    doc.formatVersion = "1.5";
            }
        }
        String prod = str(root, "producer", doc.producer);
        if (prod.length() == 0 || prod.length() > 80) throw new Exception("manifest producer 不合理");
        doc.producer = prod;
        String layout = str(root, "layout", doc.layout);
        if (layout.length() == 0 || layout.length() > 80) throw new Exception("manifest layout 不合理");
        doc.layout = layout;
        Object ll = root.get("layoutLock");
        if (ll != null) { if (!(ll instanceof Boolean)) throw new Exception("manifest layoutLock 必须是 true/false");
            doc.layoutLocked = (Boolean)ll; }
        Object fr = root.get("flowReflow");
        if (fr != null) { if (!(fr instanceof Boolean)) throw new Exception("manifest flowReflow 必须是 true/false");
            doc.flowReflow = (Boolean)fr; }
        String ld = str(root, "layoutDigest", "");
        if (ld.length() > 0 && !ld.matches("[0-9a-f]{64}")) throw new Exception("manifest layoutDigest 必须是 64 位十六进制");
        doc.layoutDigest = ld;
        String ff = str(root, "fontFamily", doc.fontFamily);
        if (ff.length() == 0 || ff.length() > 120) throw new Exception("manifest fontFamily 不合理");
        doc.fontFamily = ff;
        Object ro = root.get("readOnly");
        if (ro != null) {
            if (!(ro instanceof Boolean)) throw new Exception("manifest readOnly 必须是 true/false");
            if ((Boolean)ro) {
                String seal = str(root, "sealHash", "");
                if (!seal.matches("[0-9a-f]{64}")) throw new Exception("readOnly=true 必须带 64 位十六进制 sealHash");
                doc.readOnly = true; doc.sealHash = seal;
            } else { doc.readOnly = false; doc.sealHash = ""; }
        }
        Object sha = root.get("sha256");
        if (sha != null) asObj(sha, "manifest sha256");
    }

    // ---------- rels ----------
    static String relsXml(OfficeDual.Doc doc) {
        boolean xml = UotxTools.isXmlBranch(doc.branch);
        if (doc.relsXml != null && doc.relsXml.length() > 0)
            return UotxTools.relsForBranch(doc.relsXml, xml);
        return xml ? DEFAULT_RELS_XML : DEFAULT_RELS;
    }
    static void applyRels(String s, OfficeDual.Doc doc) throws Exception {
        String t = s.trim();
        if (!t.contains("<Relationships") || !t.contains("</Relationships>"))
            throw new Exception("rels 缺少 Relationships 根元素");
        if (!t.contains("Target=\"uotx/document.fb\"") && !t.contains("Target='uotx/document.fb'"))
            throw new Exception("rels 必须保留指向 uotx/document.fb 的 Relationship,否则文档打不开");
        boolean xml = UotxTools.isXmlBranch(doc.branch);
        boolean hasXmlRel = t.contains("Target=\"uotx/document.xml\"")
            || t.contains("Target='uotx/document.xml'")
            || t.contains("Target=\"uotx/PublicRes.xml\"")
            || t.contains("Target='uotx/PublicRes.xml'");
        if (!xml && hasXmlRel)
            throw new Exception("当前分支 UOTX 1.5(无XML):rels 不得登记 document.xml/PublicRes.xml;要 XML 请先在 manifest 把 branch 改为 UOTX/X、xmlElements 改为 true");
        if (xml && !hasXmlRel)
            throw new Exception("当前分支 UOTX/X 1.5(XML元素):rels 必须登记 uotx/document.xml 与 uotx/PublicRes.xml");
        int open = count(t, "<Relationship "), selfClose = count(t, "/>");
        if (open == 0) throw new Exception("rels 至少要有一条 Relationship");
        if (selfClose < open) throw new Exception("rels Relationship 标签未闭合");
        doc.relsXml = t + "\n";
    }
    static int count(String s, String sub) { int n = 0, i = 0;
        while ((i = s.indexOf(sub, i)) >= 0) { n++; i += sub.length(); } return n; }

    // ---------- 语法高亮区间(朴素):[start,end,colorKind] 0=键 1=字符串 2=数字/布尔 3=标签 ----------
    static List<int[]> highlight(String s, boolean xml) {
        List<int[]> out = new ArrayList<int[]>();
        if (xml) {
            Matcher m = Pattern.compile("</?[A-Za-z_][\\w:.-]*|/?>|\\b[\\w:.-]+(?==)").matcher(s);
            while (m.find()) out.add(new int[]{m.start(), m.end(), 3});
            m = Pattern.compile("\"[^\"]*\"|'[^']*'").matcher(s);
            while (m.find()) out.add(new int[]{m.start(), m.end(), 1});
        } else {
            Matcher m = Pattern.compile("\"(?:\\\\.|[^\"\\\\])*\"(\\s*:)?").matcher(s);
            while (m.find()) out.add(new int[]{m.start(), m.end() - (m.group(1) == null ? 0 : m.group(1).length()),
                m.group(1) == null ? 1 : 0});
            m = Pattern.compile("(?<![\\w\"])-?\\d+(?:\\.\\d+)?(?:[eE][+-]?\\d+)?|\\btrue\\b|\\bfalse\\b|\\bnull\\b").matcher(s);
            while (m.find()) out.add(new int[]{m.start(), m.end(), 2});
        }
        return out;
    }

    // ---------- 迷你 JSON ----------
    @SuppressWarnings("unchecked")
    static Map<String,Object> asObj(Object v, String what) throws Exception {
        if (!(v instanceof Map)) throw new Exception(what + " 必须是 JSON 对象");
        return (Map<String,Object>)v; }
    @SuppressWarnings("unchecked")
    static List<Object> asArr(Object v, String what) throws Exception {
        if (!(v instanceof List)) throw new Exception(what + " 必须是 JSON 数组");
        return (List<Object>)v; }
    static String str(Map<String,Object> m, String k, String def) throws Exception {
        Object v = m.get(k); if (v == null) return def;
        if (!(v instanceof String)) throw new Exception(k + " 必须是字符串");
        return (String)v; }
    static double num(Map<String,Object> m, String k, double def) throws Exception {
        Object v = m.get(k); if (v == null) return def;
        if (!(v instanceof Number)) throw new Exception(k + " 必须是数字");
        return ((Number)v).doubleValue(); }
    static int clampInt(double v, int lo, int hi, String what) throws Exception {
        if (Double.isNaN(v) || Double.isInfinite(v)) throw new Exception(what + " 不是有限数字");
        long r = Math.round(v);
        if (r < lo || r > hi) throw new Exception(what + " 超出范围 " + lo + ".." + hi + ": " + r);
        return (int)r; }

    static String esc(String s) { StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) { char c = s.charAt(i);
            switch (c) { case '"': b.append("\\\""); break;
                case '\\': b.append("\\\\"); break;
                case '\n': b.append("\\n"); break;
                case '\r': b.append("\\r"); break;
                case '\t': b.append("\\t"); break;
                default: if (c < 0x20) b.append(String.format("\\u%04x", (int)c));
                    else b.append(c); } }
        return b.toString(); }
    static String pretty(Object v, int indent) {
        String pad = "", pad2 = "";
        for (int i = 0; i < indent; i++) pad += "  ";
        for (int i = 0; i < indent + 1; i++) pad2 += "  ";
        if (v instanceof Map) { Map<?,?> m = (Map<?,?>)v;
            if (m.isEmpty()) return "{}";
            StringBuilder b = new StringBuilder("{\n"); boolean first = true;
            for (Map.Entry<?,?> e : m.entrySet()) {
                if (!first) b.append(",\n"); first = false;
                b.append(pad2).append('"').append(esc(String.valueOf(e.getKey()))).append("\": ")
                 .append(pretty(e.getValue(), indent + 1)); }
            return b.append("\n").append(pad).append("}").toString(); }
        if (v instanceof List) { List<?> l = (List<?>)v;
            if (l.isEmpty()) return "[]";
            boolean scalar = true;
            for (Object o : l) if (o instanceof Map || o instanceof List) scalar = false;
            if (scalar) { StringBuilder b = new StringBuilder("["); boolean first = true;
                for (Object o : l) { if (!first) b.append(", "); first = false; b.append(pretty(o, indent)); }
                return b.append("]").toString(); }
            StringBuilder b = new StringBuilder("[\n"); boolean first = true;
            for (Object o : l) { if (!first) b.append(",\n"); first = false;
                b.append(pad2).append(pretty(o, indent + 1)); }
            return b.append("\n").append(pad).append("]").toString(); }
        if (v instanceof String) return "\"" + esc((String)v) + "\"";
        if (v instanceof Boolean || v == null) return String.valueOf(v);
        if (v instanceof Number) { double d = ((Number)v).doubleValue();
            if (d == Math.rint(d) && Math.abs(d) < 1e15) return String.valueOf((long)d);
            return String.valueOf(d); }
        return "\"" + esc(String.valueOf(v)) + "\"";
    }

    static final class Json {
        final String s; int i;
        Json(String s) { this.s = s == null ? "" : s; }
        Object parse() throws Exception { Object v = value(); ws();
            if (i != s.length()) throw err("尾部多余内容"); return v; }
        Exception err(String m) { return new Exception("JSON 语法错误 @" + i + ": " + m); }
        void ws() { while (i < s.length() && " \t\r\n".indexOf(s.charAt(i)) >= 0) i++; }
        Object value() throws Exception { ws(); if (i >= s.length()) throw err("意外结束");
            char c = s.charAt(i);
            if (c == '{') return object();
            if (c == '[') return array();
            if (c == '"') return string();
            if (s.startsWith("true", i)) { i += 4; return Boolean.TRUE; }
            if (s.startsWith("false", i)) { i += 5; return Boolean.FALSE; }
            if (s.startsWith("null", i)) { i += 4; return null; }
            return number(); }
        Map<String,Object> object() throws Exception { i++; ws();
            Map<String,Object> m = new LinkedHashMap<String,Object>();
            if (i < s.length() && s.charAt(i) == '}') { i++; return m; }
            while (true) { ws(); if (i >= s.length() || s.charAt(i) != '"') throw err("对象键必须是字符串");
                String k = string(); ws();
                if (i >= s.length() || s.charAt(i) != ':') throw err("键后缺少 :");
                i++; m.put(k, value()); ws();
                if (i < s.length() && s.charAt(i) == ',') { i++; continue; }
                if (i < s.length() && s.charAt(i) == '}') { i++; return m; }
                throw err("对象缺少 , 或 }"); } }
        List<Object> array() throws Exception { i++; ws();
            List<Object> l = new ArrayList<Object>();
            if (i < s.length() && s.charAt(i) == ']') { i++; return l; }
            while (true) { l.add(value()); ws();
                if (i < s.length() && s.charAt(i) == ',') { i++; continue; }
                if (i < s.length() && s.charAt(i) == ']') { i++; return l; }
                throw err("数组缺少 , 或 ]"); } }
        String string() throws Exception { i++; StringBuilder b = new StringBuilder();
            while (i < s.length()) { char c = s.charAt(i++);
                if (c == '"') return b.toString();
                if (c == '\\') { if (i >= s.length()) break; char e = s.charAt(i++);
                    switch (e) { case '"': b.append('"'); break;
                        case '\\': b.append('\\'); break;
                        case '/': b.append('/'); break;
                        case 'b': b.append('\b'); break;
                        case 'f': b.append('\f'); break;
                        case 'n': b.append('\n'); break;
                        case 'r': b.append('\r'); break;
                        case 't': b.append('\t'); break;
                        case 'u': if (i + 4 > s.length()) throw err("\\u 转义不完整");
                            b.append((char)Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; break;
                        default: throw err("非法转义 \\" + e); } }
                else b.append(c); }
            throw err("字符串未闭合"); }
        Double number() throws Exception { int st = i;
            if (i < s.length() && s.charAt(i) == '-') i++;
            while (i < s.length() && "0123456789.eE+-".indexOf(s.charAt(i)) >= 0) i++;
            if (st == i) throw err("无法识别的值");
            try { return Double.valueOf(s.substring(st, i)); }
            catch (NumberFormatException e) { throw err("数字格式错误"); } }
    }
}
