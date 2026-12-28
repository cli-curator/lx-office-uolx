package com.lx.office;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * UOTX 双套工具核心(纯 Java,无 Android 依赖,桌面可测):
 * 检测器(魔数信标/载荷/OPC 部件/IR 盒数/XMP 档位/哈希对齐)与
 * 转换组装器(页图 JPEG 列表 -> PDF 套 + UOTX 套并列,粘合剂三件)。
 * 协议闸边界:手机端只做结构级自检,不冒充 veraPDF 全量验证。
 */
final class UotxTools {
    static final byte[] MAGIC = {'U','O','T','X',0,1,1,0,'W','E','I','F',0x10,3,0,1};
    static final Charset UTF8 = Charset.forName("UTF-8");
    // 5.6 UOTX 第一次分支:1.3 XML 版叫 UOTX/X,原版无 XML 叫 1.3 UOTX。
    // manifest branch 与 xmlElements 必须对应;UOTX 不写 document.xml/PublicRes.xml,
    // 且 _rels/.rels 与 [Content_Types].xml 都不登记 XML 部件;UOTX/X 写全并登记。
    // 5.7 编号统一(协议侧 WEIF 10003-1,5.1):10003 文档系 UOTX 1.3=10003-2 (1.3)、
    // UOTX/X=UOTP/X=10003-5;12007 压缩加密系 .part=12007-3、.micb=12007-9。
    // manifest weif 两分支同为 "10003-2 (1.3)",branchDesignation 按分支区分。
    static final String BRANCH_UOTX = "UOTX";
    static final String BRANCH_UOTXX = "UOTX/X";
    static boolean isXmlBranch(String branch) { return BRANCH_UOTXX.equals(branch); }
    /** 分支正式编号:UOTX 1.3="10003-2 (1.3)";UOTX/X=UOTP/X="10003-5"。 */
    static String branchDesignation(boolean xml) { return xml ? "10031-3" : "10031-1 (1.5)"; } // 8.3 主场10031-1,UOTX/X独立10031-3(旧10003-5)
    static String branchName(boolean xml) { return xml ? BRANCH_UOTXX : BRANCH_UOTX; }
    /** LX3.9 导出分支标注中央一处:后缀/编号/能力明示,弹窗与导出列表共用。 */
    static String branchCardTitle(boolean xml) {
        return xml ? ".uotx · UOTX/X 10031-3（推荐 · 完整说明）"
                   : ".uotx · UOTX 10031-1 (1.5)（体积小）"; }
    static String branchCardDesc(boolean xml) {
        return xml ? "后缀 .uotx · 编号 10031-3 · XML元素透明可读 · 双套并列 · 结构说明齐全，体积稍大一点"
                   : "后缀 .uotx · 编号 10031-1 (1.5) · 无XML · 双套并列 · 文件更小，自己用、传文件选这个"; }
    static String branchLabel(boolean xml) {
        return xml ? "UOTX/X .uotx 10031-3（XML完整说明）"
                   : "UOTX .uotx 10031-1 (1.5)（无XML，体积小）"; }
    static String branchLabelOf(String branch, String formatVersion) {
        String fv = formatVersion == null || formatVersion.length() == 0 ? "1.5" : formatVersion;
        if (BRANCH_UOTXX.equals(branch)) return "UOTX/X .uotx 10031-3（XML完整说明）";
        if (BRANCH_UOTX.equals(branch)) return "UOTX .uotx 10031-1 (" + fv + ")（无XML，体积小）";
        return "UOTX .uotx " + fv + "（旧版，未申报分支）"; }
    /** 从 manifest 判分支:branch 字段优先,其次 xmlElements,再其次 XML 部件存在性(5.5 旧申报);
     *  全无则返回 ""(旧 1.1)。 */
    static String manifestBranch(String man, boolean hasXmlParts) {
        if (man == null) man = "";
        String b = jsonStr(man, "branch");
        if (BRANCH_UOTX.equals(b) || BRANCH_UOTXX.equals(b)) return b;
        if (man.contains("\"xmlElements\":true") || man.contains("\"xmlElements\" : true"))
            return BRANCH_UOTXX;
        if (man.contains("\"xmlElements\":false") || man.contains("\"xmlElements\" : false"))
            return BRANCH_UOTX;
        return hasXmlParts ? BRANCH_UOTXX : ""; }
    static String manifestFormatVersion(String man) {
        if (man == null) return "";
        String fv = jsonStr(man, "formatVersion");
        if (fv.length() > 0) return fv;
        String weif = jsonStr(man, "weif"); // 旧 1.1:weif=10003-1(1.1)
        int i = weif.indexOf('('), j = weif.indexOf(')');
        return i >= 0 && j > i ? weif.substring(i + 1, j) : ""; }
    static String contentTypesXml(boolean xml) {
        return "<?xml version=\"1.0\"?><Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
            + "<Default Extension=\"fb\" ContentType=\"application/vnd.uotx.document+flatbuffers\"/>"
            + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
            + (xml ? "<Default Extension=\"xml\" ContentType=\"application/xml\"/>" : "")
            + "<Default Extension=\"png\" ContentType=\"image/png\"/><Default Extension=\"jpg\" ContentType=\"image/jpeg\"/>"
            + "<Default Extension=\"jpeg\" ContentType=\"image/jpeg\"/><Default Extension=\"webp\" ContentType=\"image/webp\"/></Types>"; }
    static String defaultRelsXml(boolean xml) {
        return "<?xml version=\"1.0\"?><Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
            + "<Relationship Id=\"rId1\" Type=\"urn:weif:10003-1:document\" Target=\"uotx/document.fb\"/>"
            + (xml ? "<Relationship Id=\"rId2\" Type=\"urn:weif:10003-1:document-xml\" Target=\"uotx/document.xml\"/>"
                   + "<Relationship Id=\"rId3\" Type=\"urn:weif:10003-1:public-res\" Target=\"uotx/PublicRes.xml\"/>" : "")
            + "</Relationships>"; }
    /** 把(可能用户手改过的)rels 调整到目标分支:无XML分支剔除 XML 部件登记,
     *  XML 分支补齐 document.xml/PublicRes.xml 登记;document.fb 登记永远保留/补齐。 */
    static String relsForBranch(String custom, boolean xml) {
        if (custom == null || custom.trim().length() == 0) return defaultRelsXml(xml);
        String r = custom.trim();
        if (!xml) {
            r = r.replaceAll("<Relationship[^>]*Target\\s*=\\s*[\"']uotx/(document|PublicRes)\\.xml[\"'][^>]*/>", "");
        } else {
            StringBuilder add = new StringBuilder();
            if (!r.contains("Target=\"uotx/document.xml\"") && !r.contains("Target='uotx/document.xml'"))
                add.append("<Relationship Id=\"rIdXml1\" Type=\"urn:weif:10003-1:document-xml\" Target=\"uotx/document.xml\"/>");
            if (!r.contains("Target=\"uotx/PublicRes.xml\"") && !r.contains("Target='uotx/PublicRes.xml'"))
                add.append("<Relationship Id=\"rIdXml2\" Type=\"urn:weif:10003-1:public-res\" Target=\"uotx/PublicRes.xml\"/>");
            if (add.length() > 0) {
                int i = r.lastIndexOf("</Relationships>");
                r = i >= 0 ? r.substring(0, i) + add + r.substring(i) : r + add;
            }
        }
        if (!r.contains("Target=\"uotx/document.fb\"") && !r.contains("Target='uotx/document.fb'")) {
            String fbRel = "<Relationship Id=\"rId1\" Type=\"urn:weif:10003-1:document\" Target=\"uotx/document.fb\"/>";
            int i = r.lastIndexOf("</Relationships>");
            r = i >= 0 ? r.substring(0, i) + fbRel + r.substring(i) : r + fbRel;
        }
        return r; }
    /** manifest 分支字段片段(branch+branchDesignation+xmlElements 对应;XML 分支另带部件路径)。
     *  5.7:branchDesignation 同步编号统一(UOTX=10003-2 (1.3),UOTX/X=UOTP/X=10003-5)。 */
    static String branchManifestJson(boolean xml) {
        return "\"branch\":\"" + branchName(xml) + "\",\"branchDesignation\":\""
            + branchDesignation(xml) + "\",\"xmlElements\":" + xml
            + (xml ? ",\"xmlReference\":\"uotx/document.xml\",\"xmlPublicRes\":\"uotx/PublicRes.xml\"" : ""); }

    // ---------- 基础 ----------
    static String sha256(byte[] b) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(b);
            StringBuilder s = new StringBuilder();
            for (byte x : d) s.append(String.format("%02x", x & 0xff));
            return s.toString();
        } catch (Exception e) { throw new RuntimeException(e); }
    }
    // 8.3 双套哈希校验锁:写完/编辑完覆盖改写原 sha256,不留旧哈希。
    static final String ZERO64 =
        "0000000000000000000000000000000000000000000000000000000000000000";
    /** 同长度覆盖 XMP 摘要字段(占位零串->新摘要),偏移/xref 不移位。 */
    static byte[] patchSealTag(byte[] pdf, String tagName, String value) {
        // 字节级同长度覆盖:绝不走 String 往返(会毁魔数/二进制流字节与偏移)
        byte[] open = ("<uotx:" + tagName + ">").getBytes(UTF8);
        int i = indexOf(pdf, open, 0); if (i < 0 || value.length() != 64) return pdf;
        int v = i + open.length; if (v + 64 > pdf.length) return pdf;
        byte[] out = pdf.clone(); byte[] val = value.getBytes(UTF8);
        System.arraycopy(val, 0, out, v, 64); return out; }
    static String sealTag(byte[] pdf, String tagName) {
        byte[] open = ("<uotx:" + tagName + ">").getBytes(UTF8);
        int i = indexOf(pdf, open, 0); if (i < 0) return "";
        int v = i + open.length; if (v + 64 > pdf.length) return "";
        return new String(pdf, v, 64, UTF8); }
    /** PDF 套摘要:pdfSha256 字段置零后整段哈希(自引用字段标准解法)。 */
    static String pdfSealHash(byte[] pdf) {
        return sha256(patchSealTag(pdf, "pdfSha256", ZERO64)); }
    static String partsDigest(Map<String, byte[]> parts) {
        return sha256(partsShaJson(parts).getBytes(UTF8)); }
    /** 落盘封印:先填 UOTX 部件摘要,再算 PDF 套摘要覆盖填入;返回封印后 PDF 套。
     *  原样保留 PDF 无占位字段时原字节不动,摘要只进 manifest。 */
    static byte[] sealPdfSet(byte[] pdfSet, Map<String, byte[]> parts) {
        if (sealTag(pdfSet, "pdfSha256").length() != 64) return pdfSet;
        byte[] a = patchSealTag(pdfSet, "uotxPartsSha256", partsDigest(parts));
        return patchSealTag(a, "pdfSha256", pdfSealHash(a)); }
    static String integrityJson(byte[] pdfSet, Map<String, byte[]> parts,
            String irSha, boolean preserve) {
        return ",\"integrity\":{\"sealVersion\":1,\"irSha256\":\"" + irSha
            + "\",\"pdfSha256\":\"" + (preserve ? sha256(pdfSet) : pdfSealHash(pdfSet))
            + "\",\"uotxPartsSha256\":\"" + partsDigest(parts)
            + "\",\"payloadOffset\":" + pdfSet.length
            + ",\"beaconOffset\":" + (preserve ? -1 : 14) + "}"; }
    static int indexOf(byte[] hay, byte[] needle, int from) {
        outer:
        for (int i = Math.max(0, from); i + needle.length <= hay.length; i++) {
            for (int j = 0; j < needle.length; j++)
                if (hay[i + j] != needle[j]) continue outer;
            return i;
        }
        return -1;
    }
    static int rd32(byte[] b, int o) {
        return (b[o] & 0xff) | ((b[o+1] & 0xff) << 8)
             | ((b[o+2] & 0xff) << 16) | ((b[o+3] & 0xff) << 24);
    }
    static int rd16(byte[] b, int o) { return (b[o] & 0xff) | ((b[o+1] & 0xff) << 8); }

    // ---------- 检测器 ----------
    static final class Detect {
        boolean isPdf, beaconOk, payloadOk, zipOk, irOk, hashOk, xmpOk, preserve;
        boolean sealPresent, sealOk, offsetOk; String sealWarn="";
        int beaconOff = -1, payloadOff = -1, pages, boxes;
        String title = "", pdfa = "", irShaPdf = "", irShaManifest = "";
        String branch = "", formatVersion = ""; boolean xmlParts;
        List<String> lines = new ArrayList<String>();
        // 原样保留模式:PDF 套原字节不动,信标@14 无法加入(会毁文件头/偏移),
        // 只载荷魔数,manifest 明示申报;双套判定按申报口径,不假装信标在。
        boolean dual() { return isPdf && payloadOk && zipOk && irOk
                && (beaconOk || preserve); }
    }

    static Detect detect(byte[] data) {
        Detect d = new Detect();
        d.isPdf = data.length > 5 && data[0]=='%' && data[1]=='P' && data[2]=='D'
                && data[3]=='F' && data[4]=='-';
        d.lines.add("文件大小: " + data.length + " B");
        d.lines.add("PDF 套(偏移0 %PDF-): " + (d.isPdf ? "有" : "无"));
        byte[] pk = new byte[MAGIC.length + 4];
        System.arraycopy(MAGIC, 0, pk, 0, MAGIC.length);
        pk[16]='P'; pk[17]='K'; pk[18]=3; pk[19]=4;
        d.payloadOff = indexOf(data, pk, 0);
        d.beaconOff = indexOf(data, MAGIC, 0);
        if (d.beaconOff == d.payloadOff) d.beaconOff = -1; // 载荷魔数不是信标
        d.beaconOk = d.beaconOff == 14;
        d.lines.add("魔数信标: " + (d.beaconOff < 0 ? "未找到"
            : "@" + d.beaconOff + (d.beaconOk ? " ✓(@14)" : " ✗(应在@14)")));
        d.payloadOk = d.payloadOff > 0;
        d.lines.add("UOTX 载荷魔数+PK: " + (d.payloadOk ? "@" + d.payloadOff + " ✓" : "未找到 ✗"));
        // XMP 档位与 IR 哈希(PDF 套内明文扫描)
        String head = new String(data, 0, Math.min(data.length,
            d.payloadOk ? d.payloadOff : data.length), UTF8);
        d.pdfa = tag(head, "pdfaid:part");
        String conf = tag(head, "pdfaid:conformance");
        if (d.pdfa.length() > 0) d.pdfa = "PDF/A-" + d.pdfa + conf.toLowerCase();
        String ua = tag(head, "pdfuaid:part");
        if (ua.length() > 0) d.pdfa += (d.pdfa.length()>0?" + ":"") + "PDF/UA-" + ua;
        d.irShaPdf = tag(head, "uotx:irSha256");
        d.xmpOk = d.pdfa.length() > 0;
        d.lines.add("XMP 协议档位: " + (d.xmpOk ? d.pdfa : "未声明"));
        if (!d.payloadOk) { d.lines.add("结论: 不是 UOTX 双套文件"); return d; }
        // OPC/ZIP 部件
        Map<String, byte[]> parts = new LinkedHashMap<String, byte[]>();
        try {
            ZipInputStream z = new ZipInputStream(new ByteArrayInputStream(
                data, d.payloadOff + 16, data.length - d.payloadOff - 16));
            ZipEntry e; byte[] buf = new byte[65536];
            while ((e = z.getNextEntry()) != null) {
                ByteArrayOutputStream o = new ByteArrayOutputStream();
                int n; while ((n = z.read(buf)) > 0) o.write(buf, 0, n);
                parts.put(e.getName(), o.toByteArray());
            }
            d.zipOk = parts.containsKey("uotx/document.fb")
                   && parts.containsKey("META-INF/manifest.json");
        } catch (Exception ex) { d.zipOk = false; }
        d.lines.add("OPC/ZIP 部件: " + parts.size() + " 件 " + parts.keySet());
        // manifest 哈希逐件核对 + 共享资源
        String man = parts.containsKey("META-INF/manifest.json")
            ? new String(parts.get("META-INF/manifest.json"), UTF8) : "";
        int badc = 0;
        d.preserve = man.contains("\"mode\":\"preserve\"");
        d.xmlParts = parts.containsKey("uotx/document.xml")
                  || parts.containsKey("uotx/PublicRes.xml");
        d.formatVersion = manifestFormatVersion(man);
        d.branch = manifestBranch(man, d.xmlParts);
        d.lines.add("分支: " + branchLabelOf(d.branch, d.formatVersion)
            + (d.branch.length() == 0 ? "(旧 1.1 兼容打开,WEIF 10003-1)"
               : BRANCH_UOTXX.equals(d.branch)
                 ? "(UOTP/X · WEIF 10031-3现行;旧10003-5)"
                 : "(WEIF 10031-1 (1.5)现行;沿革10003-2主场1.3)"));
        // 分支一致性:branch/xmlElements 与 XML 部件、rels、content-types 登记须对应
        {
            String rels = parts.containsKey("_rels/.rels")
                ? new String(parts.get("_rels/.rels"), UTF8) : "";
            String ctypes = parts.containsKey("[Content_Types].xml")
                ? new String(parts.get("[Content_Types].xml"), UTF8) : "";
            boolean relsXml = rels.contains("uotx/document.xml")
                           || rels.contains("uotx/PublicRes.xml");
            boolean ctypesXml = ctypes.contains("Extension=\"xml\"");
            boolean declaredXml = man.contains("\"xmlElements\":true");
            boolean declaredNoXml = man.contains("\"xmlElements\":false");
            String bfield = jsonStr(man, "branch");
            boolean consistent = true; String why = "";
            if (BRANCH_UOTX.equals(bfield) && (declaredXml || d.xmlParts || relsXml)) {
                consistent = false; why = "branch=UOTX 但带 XML 元素/登记"; }
            if (BRANCH_UOTXX.equals(bfield) && (declaredNoXml || !d.xmlParts)) {
                consistent = false; why = "branch=UOTX/X 但缺 XML 元素或 xmlElements=false"; }
            if (declaredXml && declaredNoXml) { consistent = false; why = "xmlElements 自相矛盾"; }
            if (bfield.length() > 0 && !BRANCH_UOTX.equals(bfield) && !BRANCH_UOTXX.equals(bfield)) {
                consistent = false; why = "branch 值不认识: " + bfield; }
            // 5.7 编号统一:branchDesignation 存在时须与 branch 对应
            // (UOTX="10003-2 (1.3)",UOTX/X=UOTP/X="10003-5");缺席=编号统一前旧文件,不判不一致。
            String bdes = jsonStr(man, "branchDesignation");
            boolean legacyDes = "10003-5".equals(bdes) || "10003-2 (1.3)".equals(bdes) || "10031-1 (1.5)".equals(bdes);
            if (bdes.length() > 0 && bfield.length() > 0
                    && !bdes.equals(branchDesignation(BRANCH_UOTXX.equals(bfield)))
                    && !(legacyDes && !"1.5".equals(d.formatVersion))) {
                consistent = false;
                why = "branchDesignation=" + bdes + " 与 branch=" + bfield + " 编号不对应"; }
            d.lines.add("分支一致性(branch/xmlElements/部件/rels/content-types): "
                + (consistent ? "对应 ✓(XML部件=" + (d.xmlParts ? "有" : "无")
                        + ",rels登记=" + (relsXml ? "有" : "无")
                        + ",content-types xml=" + (ctypesXml ? "有" : "无") + ")"
                              : "不一致 ✗ " + why));
            if (!consistent) badc++;
        }
        if (d.preserve) d.lines.add("模式: 原样保留(PDF 套原字节不动,信标@14 申报缺席,只载荷魔数)");
        int okc = 0; // badc 已在分支一致性处声明
        // 哈希只在 sha256 段内查:xmlReference/fontPart 等字段值与部件名同名,
        // 全文查会先命中字段值而漏验 XML/字体部件哈希(5.5 旧漏检,5.6 修)。
        int shaAt = man.indexOf("\"sha256\"");
        String shaSeg = shaAt >= 0 ? man.substring(shaAt) : man;
        for (Map.Entry<String, byte[]> en : parts.entrySet()) {
            if (en.getKey().equals("META-INF/manifest.json")) continue;
            String want = jsonStr(shaSeg, en.getKey());
            if (want.length() == 64) {
                if (want.equals(sha256(en.getValue()))) okc++; else badc++;
            }
        }
        d.irShaManifest = jsonStr(shaSeg, "uotx/document.fb");
        d.lines.add("部件哈希核对: " + okc + " 件一致" + (badc>0 ? ", " + badc + " 件不一致 ✗" : " ✓"));
        int sh = man.indexOf("sharedResources");
        if (sh >= 0) {
            String seg = man.substring(sh, Math.min(man.length(), sh + 400));
            long off = jsonNum(seg, "offset"), len = jsonNum(seg, "length");
            String want = jsonStr(seg, "sha256");
            boolean sok = off >= 0 && len > 0 && off + len <= data.length
                && want.equals(sha256(slice(data, (int)off, (int)len)));
            d.lines.add("共享资源(只存一份): offset=" + off + " length=" + len
                + (sok ? " 哈希一致 ✓" : " 哈希不一致 ✗"));
            if (!sok) badc++;
        }
        // IR
        byte[] fb = parts.get("uotx/document.fb");
        if (fb != null) {
            try {
                int[] pc = parseFb(fb, d);
                d.pages = pc[0]; d.boxes = pc[1]; d.irOk = true;
            } catch (Exception ex) { d.irOk = false; }
        }
        d.lines.add("IR(document.fb): " + (d.irOk
            ? d.pages + " 页 / " + d.boxes + " boxes,标题「" + d.title + "」"
            : "解析失败 ✗"));
        if (d.preserve) {
            // 原样保留:源 XMP 无 uotx:irSha256(不动原字节),对齐改走
            // manifest 的 IR 哈希 + 源 PDF 套整段哈希(源长=载荷偏移)
            String srcSha = jsonStr(man, "sourceSha256");
            long srcLen = jsonNum(man, "sourceLength");
            d.hashOk = fb != null && d.irShaManifest.equals(sha256(fb))
                && srcLen == d.payloadOff && srcSha.length() == 64
                && srcSha.equals(sha256(slice(data, 0, d.payloadOff)));
            d.lines.add("哈希对齐(原样保留:manifest IR=实测,源 PDF 套整段哈希=manifest 申报): "
                + (d.hashOk ? "一致 ✓" : "不一致/缺失 ✗"));
        } else {
            d.hashOk = d.irShaPdf.length() == 64 && d.irShaPdf.equals(d.irShaManifest)
                    && fb != null && d.irShaPdf.equals(sha256(fb));
            d.lines.add("IR 哈希对齐(PDF XMP=manifest=实测): "
                + (d.hashOk ? "一致 ✓" : "不一致/缺失 ✗"));
        }
        // 8.3 双套哈希校验锁:manifest integrity 三摘要重算核对+偏移断言。
        {
            int ia = man.indexOf("\"integrity\"");
            d.sealPresent = ia >= 0;
            if (d.sealPresent) {
                String seg = man.substring(ia, Math.min(man.length(), ia + 600));
                String mIr = jsonStr(seg, "irSha256");
                String mPdf = jsonStr(seg, "pdfSha256");
                String mParts = jsonStr(seg, "uotxPartsSha256");
                long mOff = jsonNum(seg, "payloadOffset");
                byte[] pdfSet = slice(data, 0, d.payloadOff);
                String realParts = partsDigest(parts);
                String realPdf = d.preserve ? sha256(pdfSet) : pdfSealHash(pdfSet);
                boolean irOk2 = fb != null && mIr.equals(sha256(fb));
                boolean pdfOk2 = mPdf.equals(realPdf);
                boolean partsOk2 = mParts.equals(realParts);
                // XMP 双写核对(非原样保留):XMP 三摘要须与 manifest 一致
                boolean xmpSealOk = d.preserve
                    || (mIr.equals(d.irShaPdf)
                        && mPdf.equals(sealTag(pdfSet, "pdfSha256"))
                        && mParts.equals(sealTag(pdfSet, "uotxPartsSha256")));
                // 偏移断言:载荷偏移=PDF套长,信标@14,EOCD 中央目录相对偏移自洽,
                // 共享尾巴 startxref 指向 xref 表
                boolean eocdOk = false, sxOk = false;
                int zipStart = d.payloadOff + 16;
                for (int i = data.length - 22; i >= zipStart; i--) {
                    if (data[i]=='P' && data[i+1]=='K' && data[i+2]==5 && data[i+3]==6) {
                        int cdSize = rd32(data, i + 12), cdOff = rd32(data, i + 16);
                        eocdOk = zipStart + cdOff + cdSize == i;
                        int cmt = rd16(data, i + 20);
                        String tail = new String(data, i + 22,
                            Math.min(cmt, data.length - i - 22), UTF8);
                        long sx = -1;
                        int si = tail.indexOf("startxref");
                        if (si >= 0) {
                            String num = tail.substring(si + 9).replaceAll("[^0-9]", " ").trim();
                            if (num.length() > 0)
                                try { sx = Long.parseLong(num.split(" ")[0]); } catch (Exception e) {}
                        }
                        sxOk = sx >= 0 && sx + 4 <= d.payloadOff
                            && data[(int)sx]=='x' && data[(int)sx+1]=='r'
                            && data[(int)sx+2]=='e' && data[(int)sx+3]=='f';
                        break; } }
                d.offsetOk = mOff == d.payloadOff && (d.preserve || d.beaconOk)
                    && eocdOk && sxOk;
                d.sealOk = irOk2 && pdfOk2 && partsOk2 && xmpSealOk && d.offsetOk;
                if (!d.sealOk) {
                    StringBuilder w = new StringBuilder("双套哈希校验锁不一致:");
                    if (!irOk2) w.append(" IR摘要");
                    if (!pdfOk2) w.append(" PDF套摘要(疑外部工具改过)");
                    if (!partsOk2) w.append(" UOTX部件摘要");
                    if (!xmpSealOk) w.append(" XMP双写");
                    if (!d.offsetOk) w.append(" 偏移/xref");
                    d.sealWarn = w.toString(); badc++; }
                d.lines.add("双套哈希校验锁(IR/PDF套/UOTX部件三摘要+XMP双写): "
                    + (d.sealOk ? "一致 ✓" : "不一致 ✗ " + d.sealWarn));
                d.lines.add("偏移断言(载荷偏移/信标@14/ZIP中央目录/startxref): "
                    + (d.offsetOk ? "精确 ✓" : "不一致 ✗"));
            } else {
                d.sealOk = d.hashOk; d.offsetOk = d.preserve || d.beaconOk;
                d.lines.add("双套哈希校验锁: 旧文件无 integrity 段(保存后覆盖改写补齐)");
            }
        }
        d.lines.add("结论: " + (d.dual() && badc == 0
            ? branchLabelOf(d.branch, d.formatVersion) + " 双套并列成立(PDF 套+UOTX 套+粘合剂)"
            : "双套不完整,见上 ✗"));
        d.lines.add("注: 手机端为结构级检测;完整协议合规以桌面 veraPDF 为准,不冒充全过。");
        return d;
    }
    static byte[] slice(byte[] b, int o, int n) {
        byte[] r = new byte[n]; System.arraycopy(b, o, r, 0, n); return r;
    }
    static String tag(String s, String name) {
        int i = s.indexOf("<" + name + ">");
        if (i < 0) return "";
        int j = s.indexOf("</" + name + ">", i);
        return j < 0 ? "" : s.substring(i + name.length() + 2, j).trim();
    }
    static String jsonStr(String s, String key) {
        int i = s.indexOf("\"" + key + "\"");
        if (i < 0) return "";
        int c = s.indexOf(':', i); if (c < 0) return "";
        int q1 = s.indexOf('"', c); if (q1 < 0) return "";
        int q2 = s.indexOf('"', q1 + 1); if (q2 < 0) return "";
        return s.substring(q1 + 1, q2);
    }
    static long jsonNum(String s, String key) {
        int i = s.indexOf("\"" + key + "\"");
        if (i < 0) return -1;
        int c = s.indexOf(':', i); if (c < 0) return -1;
        int p = c + 1;
        while (p < s.length() && (s.charAt(p)==' ')) p++;
        int q = p;
        while (q < s.length() && Character.isDigit(s.charAt(q))) q++;
        try { return Long.parseLong(s.substring(p, q)); } catch (Exception e) { return -1; }
    }
    // FlatBuffers IR 读取(schema/document.fbs)
    static int field(byte[] b, int t, int slot) {
        int vt = t - rd32(b, t);
        if (4 + slot * 2 + 2 > rd16(b, vt)) return 0;
        int fo = rd16(b, vt + 4 + slot * 2);
        return fo == 0 ? 0 : t + fo;
    }
    static String fbStr(byte[] b, int t, int slot) {
        int fo = field(b, t, slot); if (fo == 0) return "";
        int sp = fo + rd32(b, fo); int n = rd32(b, sp);
        return new String(b, sp + 4, n, UTF8);
    }
    static int[] parseFb(byte[] b, Detect d) {
        if (b.length < 8 || b[4]!='U' || b[5]!='O' || b[6]!='T' || b[7]!='X')
            throw new IllegalArgumentException("fb file-id");
        int root = rd32(b, 0);
        d.title = fbStr(b, root, 3);
        int fo = field(b, root, 4); int pp = fo + rd32(b, fo);
        int np = rd32(b, pp), boxes = 0;
        for (int i = 0; i < np; i++) {
            int e = pp + 4 + i * 4; int page = e + rd32(b, e);
            int bf = field(b, page, 2);
            if (bf != 0) { int bp = bf + rd32(b, bf); boxes += rd32(b, bp); }
        }
        return new int[]{np, boxes};
    }

    // ---------- FlatBuffers IR 写入(前向组装,子对象在父表之后) ----------
    static final class FbOut {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        List<int[]> patches = new ArrayList<int[]>(); // [fieldPos, targetPos]
        int pos() { return o.size(); }
        void align(int a) { while (o.size() % a != 0) o.write(0); }
        void u8(int v) { o.write(v & 0xff); }
        void u16(int v) { u8(v); u8(v >> 8); }
        void u32(int v) { u16(v); u16(v >> 16); }
        void bytes(byte[] b) { o.write(b, 0, b.length); }
        int string(String s) {
            byte[] b = s.getBytes(UTF8); align(4);
            int p = pos(); u32(b.length); bytes(b); u8(0); align(4);
            return p;
        }
        /** 写表:fields[slot]={size,align,value,isOffsetTargetPos(-1=标量)};返回表位置。
         *  offset 型字段值先占位,目标位置已知时直接算相对偏移(目标须在字段之后)。 */
        int table(int slots, int[][] fields) {
            // 计算表内布局
            int[] offs = new int[slots]; int cur = 4;
            for (int s = 0; s < slots; s++) {
                if (fields[s] == null) continue;
                int a = fields[s][1];
                cur = (cur + a - 1) / a * a;
                offs[s] = cur; cur += fields[s][0];
            }
            int tableLen = cur;
            align(2);
            int vtPos = pos();
            u16(4 + slots * 2); u16(tableLen);
            for (int s = 0; s < slots; s++) u16(offs[s]);
            align(4);
            int tPos = pos();
            u32(tPos - vtPos); // soffset 回指 vtable
            for (int s = 0; s < slots; s++) {
                if (fields[s] == null) continue;
                while (pos() < tPos + offs[s]) u8(0);
                int size = fields[s][0], val = fields[s][2];
                if (fields[s][3] == 1) { // uoffset 占位,稍后 patch
                    patches.add(new int[]{pos(), val});
                    u32(0);
                } else if (size == 1) u8(val);
                else if (size == 2) u16(val);
                else u32(val);
            }
            while (pos() < tPos + tableLen) u8(0);
            align(4);
            return tPos;
        }
        /** offset 向量:元素目标位置稍后 patch(先占位) */
        int offsetVector(int n) {
            align(4); int p = pos(); u32(n);
            for (int i = 0; i < n; i++) u32(0);
            return p;
        }
        void patchVecElem(int vecPos, int idx, int targetPos) {
            patches.add(new int[]{vecPos + 4 + idx * 4, targetPos});
        }
        byte[] finish(int rootPos) {
            byte[] b = o.toByteArray();
            // root uoffset 在 0 处
            put32(b, 0, rootPos);
            for (int[] p : patches) put32(b, p[0], p[1] - p[0]);
            return b;
        }
        static void put32(byte[] b, int o, int v) {
            b[o]=(byte)v; b[o+1]=(byte)(v>>8); b[o+2]=(byte)(v>>16); b[o+3]=(byte)(v>>24);
        }
    }
    static int[] f(int size, int align, int val) { return new int[]{size, align, val, 0}; }
    static int[] fo(int targetPos) { return new int[]{4, 4, targetPos, 1}; }

    /** 生成 document.fb:每页一个 image box(光栅转换),尺寸 1/100mm */
    static byte[] buildFb(String title, int[][] pageMm100) {
        return buildFbMode(title, pageMm100, false);
    }
    /** preserve=true:每页一个页级 text box(粗粒度申报,PDF 套为权威正文) */
    static byte[] buildFbMode(String title, int[][] pageMm100, boolean preserve) {
        FbOut fb = new FbOut();
        fb.u32(0); fb.bytes(new byte[]{'U','O','T','X'}); // 头:root 占位+file-id
        // Document 表(子对象随后写,patch)
        int[][] doc = new int[5][];
        doc[1] = f(2, 2, 1); doc[2] = f(2, 2, 1);
        // offset 字段目标未知:先用 -1 占位,记录 patch 序号后回填 target
        doc[0] = fo(-1); doc[3] = fo(-1); doc[4] = fo(-1);
        int docPos = fb.table(5, doc);
        int magicPos = fb.string("UOTX");
        int titlePos = fb.string(title);
        int pagesVec = fb.offsetVector(pageMm100.length);
        // 回填 Document 三个 offset patch 的 target(按加入顺序)
        fb.patches.get(0)[1] = magicPos;
        fb.patches.get(1)[1] = titlePos;
        fb.patches.get(2)[1] = pagesVec;
        for (int i = 0; i < pageMm100.length; i++) {
            int w = pageMm100[i][0], h = pageMm100[i][1];
            int patchBase = fb.patches.size();
            int[][] page = new int[3][];
            page[0] = f(4, 4, w); page[1] = f(4, 4, h); page[2] = fo(-1);
            int pagePos = fb.table(3, page);
            fb.patchVecElem(pagesVec, i, pagePos);
            int boxesVec = fb.offsetVector(1);
            fb.patches.get(patchBase)[1] = boxesVec;
            int boxPatchBase = fb.patches.size();
            int[][] box = new int[10][];
            box[0] = f(4, 4, i + 1);
            box[1] = f(4, 4, 0); box[2] = f(4, 4, 0);
            box[3] = f(4, 4, w); box[4] = f(4, 4, h);
            box[5] = f(1, 1, preserve ? 0 : 1); // kind:0=text 1=image
            box[6] = fo(-1); box[9] = fo(-1);
            int boxPos = fb.table(10, box);
            fb.patchVecElem(boxesVec, 0, boxPos);
            int textPos = fb.string(preserve
                ? "page-" + (i + 1) + " preserved: PDF set authoritative,"
                  + " IR page-level only (declared coarse)"
                : "page-" + (i + 1) + " raster");
            int refPos = fb.string(preserve ? "" : "media/page-" + (i + 1) + ".jpg");
            fb.patches.get(boxPatchBase)[1] = textPos;
            fb.patches.get(boxPatchBase + 1)[1] = refPos;
        }
        return fb.finish(docPos);
    }

    // ---------- 转换组装:页图 -> 双套 ----------
    static final class PageImg {
        byte[] jpeg; int wPx, hPx; double wPt, hPt;
        PageImg(byte[] j, int w, int h, double wp, double hp) {
            jpeg=j; wPx=w; hPx=h; wPt=wp; hPt=hp;
        }
    }
    static String xmp(String title, String irSha) {
        String t = title.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
        return "<?xpacket begin=\"\ufeff\" id=\"W5M0MpCehiHzreSzNTczkc9d\"?>\n"
          + "<x:xmpmeta xmlns:x=\"adobe:ns:meta/\"><rdf:RDF xmlns:rdf=\"http://www.w3.org/1999/02/22-rdf-syntax-ns#\">\n"
          + "<rdf:Description rdf:about=\"\" xmlns:pdfaid=\"http://www.aiim.org/pdfa/ns/id/\"><pdfaid:part>3</pdfaid:part><pdfaid:conformance>B</pdfaid:conformance></rdf:Description>\n"
          + "<rdf:Description rdf:about=\"\" xmlns:dc=\"http://purl.org/dc/elements/1.1/\"><dc:title><rdf:Alt><rdf:li xml:lang=\"x-default\">" + t + "</rdf:li></rdf:Alt></dc:title></rdf:Description>\n"
          + "<rdf:Description rdf:about=\"\" xmlns:pdf=\"http://ns.adobe.com/pdf/1.3/\"><pdf:Producer>UOTP converter (WEIF 10031-1 (1.5))</pdf:Producer></rdf:Description>\n"
          + "<rdf:Description rdf:about=\"\" xmlns:uotx=\"urn:weif:10003-1:uotx\"><uotx:irSha256>" + irSha + "</uotx:irSha256><uotx:pdfSha256>" + ZERO64 + "</uotx:pdfSha256><uotx:uotxPartsSha256>" + ZERO64 + "</uotx:uotxPartsSha256></rdf:Description>\n"
          + "<rdf:Description rdf:about=\"\" xmlns:pdfaExtension=\"http://www.aiim.org/pdfa/ns/extension/\" xmlns:pdfaSchema=\"http://www.aiim.org/pdfa/ns/schema#\" xmlns:pdfaProperty=\"http://www.aiim.org/pdfa/ns/property#\"><pdfaExtension:schemas><rdf:Bag><rdf:li rdf:parseType=\"Resource\"><pdfaSchema:schema>UOTX</pdfaSchema:schema><pdfaSchema:namespaceURI>urn:weif:10003-1:uotx</pdfaSchema:namespaceURI><pdfaSchema:prefix>uotx</pdfaSchema:prefix><pdfaSchema:property><rdf:Seq><rdf:li rdf:parseType=\"Resource\"><pdfaProperty:name>irSha256</pdfaProperty:name><pdfaProperty:valueType>Text</pdfaProperty:valueType><pdfaProperty:category>internal</pdfaProperty:category><pdfaProperty:description>SHA-256 of shared IR</pdfaProperty:description></rdf:li><rdf:li rdf:parseType=\"Resource\"><pdfaProperty:name>pdfSha256</pdfaProperty:name><pdfaProperty:valueType>Text</pdfaProperty:valueType><pdfaProperty:category>internal</pdfaProperty:category><pdfaProperty:description>SHA-256 of PDF set with this field zeroed</pdfaProperty:description></rdf:li><rdf:li rdf:parseType=\"Resource\"><pdfaProperty:name>uotxPartsSha256</pdfaProperty:name><pdfaProperty:valueType>Text</pdfaProperty:valueType><pdfaProperty:category>internal</pdfaProperty:category><pdfaProperty:description>SHA-256 of UOTX parts hash table</pdfaProperty:description></rdf:li></rdf:Seq></pdfaSchema:property></rdf:li><rdf:li rdf:parseType=\"Resource\"><pdfaSchema:property><rdf:Seq><rdf:li rdf:parseType=\"Resource\"><pdfaProperty:name>uotxPartsSha256</pdfaProperty:name><pdfaProperty:valueType>Text</pdfaProperty:valueType><pdfaProperty:category>internal</pdfaProperty:category><pdfaProperty:description>SHA-256 of UOTX parts hash table</pdfaProperty:description></rdf:li></rdf:Seq></pdfaSchema:property></rdf:li></rdf:Seq></pdfaSchema:property></rdf:li></rdf:Bag></pdfaExtension:schemas></rdf:Description>\n"
          + "</rdf:RDF></x:xmpmeta>\n<?xpacket end=\"w\"?>";
    }
    static byte[] cat(Object... parts) {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (Object p : parts) {
            byte[] b = p instanceof byte[] ? (byte[])p : String.valueOf(p).getBytes(UTF8);
            o.write(b, 0, b.length);
        }
        return o.toByteArray();
    }
    /** 组装双套:PDF 套(光栅页图,3b 形状声明)+ UOTX 套(OPC/ZIP)+ 粘合剂。
     *  返回完整 .uotx 字节。icc 为 sRGB ICC 字节(可空,空则无 OutputIntent)。 */
    static byte[] assembleDual(String title, List<PageImg> pages, byte[] icc) throws Exception {
        return assembleDual(title, pages, icc, true); }
    static byte[] assembleDual(String title, List<PageImg> pages, byte[] icc, boolean xmlBranch)
            throws Exception {
        int[][] mm = new int[pages.size()][2];
        for (int i = 0; i < pages.size(); i++) {
            mm[i][0] = (int)Math.round(pages.get(i).wPt * 2540.0 / 72.0);
            mm[i][1] = (int)Math.round(pages.get(i).hPt * 2540.0 / 72.0);
        }
        byte[] fb = buildFb(title, mm);
        String irSha = sha256(fb);
        // ---- PDF 套 ----
        int n = pages.size();
        int xmpId = 3 + n * 3, iccId = xmpId + 1, infoId = iccId + 1;
        int total = infoId;
        List<byte[]> objs = new ArrayList<byte[]>();
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < n; i++) kids.append(3 + i * 3).append(" 0 R ");
        objs.add(cat("<< /Type /Catalog /Pages 2 0 R /Metadata " + xmpId + " 0 R"
            + (icc != null ? " /OutputIntents [<< /Type /OutputIntent /S /GTS_PDFA1"
              + " /OutputConditionIdentifier (sRGB IEC61966-2.1)"
              + " /Info (sRGB IEC61966-2.1) /DestOutputProfile " + iccId + " 0 R >>]" : "")
            + " >>"));
        objs.add(cat("<< /Type /Pages /Kids [" + kids + "] /Count " + n + " >>"));
        for (int i = 0; i < n; i++) {
            PageImg p = pages.get(i);
            int pageId = 3 + i * 3, contId = pageId + 1, imgId = pageId + 2;
            objs.add(cat(String.format(
                "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 %.2f %.2f]"
                + " /Resources << /XObject << /Im0 %d 0 R >> >> /Contents %d 0 R >>",
                p.wPt, p.hPt, imgId, contId)));
            byte[] content = String.format("q %.2f 0 0 %.2f 0 0 cm /Im0 Do Q",
                p.wPt, p.hPt).getBytes(UTF8);
            objs.add(cat("<< /Length " + content.length + " >>\nstream\n", content, "\nendstream"));
            objs.add(cat("<< /Type /XObject /Subtype /Image /Width " + p.wPx
                + " /Height " + p.hPx + " /ColorSpace /DeviceRGB /BitsPerComponent 8"
                + " /Filter /DCTDecode /Length " + p.jpeg.length + " >>\nstream\n",
                p.jpeg, "\nendstream"));
        }
        byte[] xmpB = xmp(title, irSha).getBytes(UTF8);
        objs.add(cat("<< /Type /Metadata /Subtype /XML /Length " + xmpB.length
            + " >>\nstream\n", xmpB, "\nendstream"));
        if (icc != null) {
            java.util.zip.Deflater def = new java.util.zip.Deflater(9);
            def.setInput(icc); def.finish();
            byte[] tmp = new byte[icc.length + 64];
            int cl = def.deflate(tmp);
            objs.add(cat("<< /Length " + cl + " /Filter /FlateDecode /N 3 >>\nstream\n",
                slice(tmp, 0, cl), "\nendstream"));
        } else objs.add(cat("<< >>"));
        String tEsc = title.replace("\\","\\\\").replace("(","\\(").replace(")","\\)");
        objs.add(cat("<< /Title (" + tEsc + ") /Producer (UOTP converter) >>"));
        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        pdf.write(cat("%PDF-1.7\n%".getBytes(UTF8),
            new byte[]{(byte)0xe2,(byte)0xe3,(byte)0xcf,(byte)0xd3}));
        pdf.write(MAGIC); pdf.write('\n'); // 信标 @14
        int[] offs = new int[total];
        for (int i = 0; i < objs.size(); i++) {
            offs[i] = pdf.size();
            pdf.write(cat((i + 1) + " 0 obj\n", objs.get(i), "\nendobj\n"));
        }
        int xref = pdf.size();
        StringBuilder xr = new StringBuilder();
        xr.append("xref\n0 ").append(total + 1).append("\n0000000000 65535 f \n");
        for (int o : offs) xr.append(String.format("%010d 00000 n \n", o));
        String docid = irSha.substring(0, 32);
        xr.append("trailer\n<< /Size ").append(total + 1)
          .append(" /Root 1 0 R /Info ").append(infoId).append(" 0 R /ID [<")
          .append(docid).append("><").append(docid).append(">] >>\nstartxref\n")
          .append(xref).append("\n%%EOF\n");
        pdf.write(xr.toString().getBytes(UTF8));
        byte[] pdfSet = pdf.toByteArray();
        // ---- UOTX 套 ----
        Map<String, byte[]> parts = new LinkedHashMap<String, byte[]>();
        parts.put("mimetype", "application/vnd.uotx+zip".getBytes(UTF8));
        parts.put("[Content_Types].xml", contentTypesXml(xmlBranch).getBytes(UTF8));
        parts.put("_rels/.rels", defaultRelsXml(xmlBranch).getBytes(UTF8));
        parts.put("uotx/document.fb", fb);
        if (xmlBranch) {
            parts.put("uotx/document.xml", pageXml(title, mm, false).getBytes(UTF8));
            parts.put("uotx/PublicRes.xml", publicResXml13().getBytes(UTF8));
        }
        StringBuilder man = new StringBuilder(
            "{\"format\":\"UOTX\",\"formatVersion\":\"1.5\",\"weif\":\"10031-1(1.5)\",\"producer\":\"UOTP converter\","
            + branchManifestJson(xmlBranch) + ",\"sha256\":{");
        boolean first = true;
        for (Map.Entry<String, byte[]> e : parts.entrySet()) {
            if (!first) man.append(',');
            first = false;
            man.append('"').append(e.getKey()).append("\":\"")
               .append(sha256(e.getValue())).append('"');
        }
        man.append('}');
        byte[] sealedPdf = sealPdfSet(pdfSet, parts);
        man.append(integrityJson(sealedPdf, parts, irSha, false)).append('}');
        parts.put("META-INF/manifest.json", man.toString().getBytes(UTF8));
        return cat(sealedPdf, MAGIC, zipParts(parts, xref));
    }

    /** OPC/ZIP 部件打包(deflate-9,mimetype 首条 stored)+ 共享尾巴:
     *  startxref/%%EOF 进 ZIP EOCD comment,PDF 读取器从文件尾找得到。 */
    static byte[] zipParts(Map<String, byte[]> parts, long xref) throws Exception {
        ByteArrayOutputStream zipBuf = new ByteArrayOutputStream();
        ZipOutputStream z = new ZipOutputStream(zipBuf);
        z.setLevel(9);
        for (Map.Entry<String, byte[]> e : parts.entrySet()) {
            ZipEntry ze = new ZipEntry(e.getKey());
            ze.setTime(315532800000L); // 1980-01-01
            if (e.getKey().equals("mimetype")) {
                ze.setMethod(ZipEntry.STORED);
                ze.setSize(e.getValue().length);
                java.util.zip.CRC32 crc = new java.util.zip.CRC32();
                crc.update(e.getValue()); ze.setCrc(crc.getValue());
            }
            z.putNextEntry(ze); z.write(e.getValue()); z.closeEntry();
        }
        z.close();
        byte[] zip = zipBuf.toByteArray();
        byte[] tail = ("\nstartxref\n" + xref + "\n%%EOF\n").getBytes(UTF8);
        int eocd = -1;
        for (int i = zip.length - 22; i >= 0; i--)
            if (zip[i]=='P' && zip[i+1]=='K' && zip[i+2]==5 && zip[i+3]==6) { eocd = i; break; }
        if (eocd < 0) throw new IllegalStateException("zip eocd");
        zip[eocd + 20] = (byte)(tail.length & 0xff);
        zip[eocd + 21] = (byte)(tail.length >> 8);
        return cat(zip, tail);
    }

    static Map<String, byte[]> opcParts(byte[] fb, String manifestJson) {
        return opcParts(fb, manifestJson, null);
    }
    static Map<String, byte[]> opcParts(byte[] fb, String manifestJson, String relsXml) {
        return opcParts(fb, manifestJson, relsXml, true); }
    static Map<String, byte[]> opcParts(byte[] fb, String manifestJson, String relsXml,
            boolean xmlBranch) {
        Map<String, byte[]> parts = new LinkedHashMap<String, byte[]>();
        parts.put("mimetype", "application/vnd.uotx+zip".getBytes(UTF8));
        parts.put("[Content_Types].xml", contentTypesXml(xmlBranch).getBytes(UTF8));
        parts.put("_rels/.rels", relsForBranch(relsXml, xmlBranch).getBytes(UTF8));
        parts.put("uotx/document.fb", fb);
        parts.put("META-INF/manifest.json", manifestJson.getBytes(UTF8));
        return parts;
    }
    static String partsShaJson(Map<String, byte[]> parts) {
        StringBuilder man = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, byte[]> e : parts.entrySet()) {
            if (e.getKey().equals("META-INF/manifest.json")) continue;
            if (!first) man.append(',');
            first = false;
            man.append('"').append(e.getKey()).append("\":\"")
               .append(sha256(e.getValue())).append('"');
        }
        return man.toString();
    }
    /** 源 PDF 最后一个 startxref 值(共享尾巴复用,偏移因原字节不动而仍有效) */
    static long lastStartxref(byte[] pdf) {
        String tail = new String(pdf, Math.max(0, pdf.length - 4096),
            Math.min(4096, pdf.length), UTF8);
        int i = tail.lastIndexOf("startxref");
        if (i < 0) return -1;
        int p = i + 9;
        while (p < tail.length() && !Character.isDigit(tail.charAt(p))) p++;
        int q = p;
        while (q < tail.length() && Character.isDigit(tail.charAt(q))) q++;
        try { return Long.parseLong(tail.substring(p, q)); }
        catch (Exception e) { return -1; }
    }

    /** 原样保留模式(1.7):PDF 套 = 源文件原字节一字不动(合规归源协议家族,
     *  UOTP 只管转换),尾部并列追加薄 UOTX 套。信标@14 无法加入——插入会
     *  移位毁 xref/线性化,同长度覆写会毁文件头——申报缺席,只载荷魔数。
     *  IR 为页级盒子粗粒度申报,正文以 PDF 套为准。体积只增 UOTX 套几 KB。 */
    /** UOTX/X 1.3 XML元素(页级路径):与IR同源的document.xml,manifest标branch/formatVersion。 */
    static String pageXml(String title, int[][] pageMm100, boolean preserve) {
        String t = title.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
          .append("<!-- UOTX/X格式1.5 XML元素:页级,与document.fb同源 -->\n")
          .append("<ofd:Document xmlns:ofd=\"http://www.ofdspec.org/2016\" Format=\"UOTX/X\" FormatVersion=\"1.5\" Version=\"1.5\">\n")
          .append("<ofd:CommonData><ofd:PageArea><ofd:PhysicalBox>0 0 ")
          .append(pageMm100.length>0?pageMm100[0][0]/100.0:210).append(' ')
          .append(pageMm100.length>0?pageMm100[0][1]/100.0:297)
          .append("</ofd:PhysicalBox></ofd:PageArea><ofd:PublicRes>PublicRes.xml</ofd:PublicRes></ofd:CommonData>\n<ofd:Pages>\n");
        for (int i=0;i<pageMm100.length;i++) {
            sb.append("<ofd:Page ID=\"").append(i+1).append("\"><ofd:Area><ofd:PhysicalBox>0 0 ")
              .append(pageMm100[i][0]/100.0).append(' ').append(pageMm100[i][1]/100.0)
              .append("</ofd:PhysicalBox></ofd:Area><ofd:Content><ofd:Layer ID=\"1\">")
              .append("<ofd:TextObject ID=\"1\" Boundary=\"0 0 ")
              .append(pageMm100[i][0]/100.0).append(' ').append(pageMm100[i][1]/100.0)
              .append("\" Font=\"1\" Size=\"4.233\"><ofd:TextCode X=\"0\" Y=\"3.72\">")
              .append(preserve ? "page-"+(i+1)+" preserved: PDF set authoritative, IR page-level only (declared coarse)"
                               : "page-"+(i+1)+" raster")
              .append("</ofd:TextCode></ofd:TextObject></ofd:Layer></ofd:Content></ofd:Page>\n");
        }
        sb.append("</ofd:Pages>\n</ofd:Document>\n");
        return sb.toString();
    }
    static String publicResXml13() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
          + "<ofd:Res xmlns:ofd=\"http://www.ofdspec.org/2016\" Format=\"UOTX/X\" FormatVersion=\"1.5\" BaseLoc=\"../media\">\n"
          + "<ofd:Fonts><ofd:Font ID=\"1\" FontName=\"Noto Sans CJK SC\" FamilyName=\"Noto Sans CJK SC\"/></ofd:Fonts>\n"
          + "<ofd:MultiMedias></ofd:MultiMedias>\n</ofd:Res>\n";
    }

    static byte[] assemblePreserve(String title, byte[] srcPdf, int[][] pageMm100)
            throws Exception { return assemblePreserve(title, srcPdf, pageMm100, true); }
    static byte[] assemblePreserve(String title, byte[] srcPdf, int[][] pageMm100,
            boolean xmlBranch) throws Exception {
        if (srcPdf.length < 5 || srcPdf[0]!='%' || srcPdf[1]!='P')
            throw new Exception("不是 PDF 文件(魔数不符)");
        long xref = lastStartxref(srcPdf);
        if (xref < 0) throw new Exception("源 PDF 找不到 startxref,无法原样保留");
        byte[] fb = buildFbMode(title, pageMm100, true);
        Map<String, byte[]> parts = opcParts(fb, "", null, xmlBranch);
        if (xmlBranch) {
            parts.put("uotx/document.xml", pageXml(title, pageMm100, true).getBytes(UTF8));
            parts.put("uotx/PublicRes.xml", publicResXml13().getBytes(UTF8));
        }
        String man = "{\"format\":\"UOTX\",\"formatVersion\":\"1.5\",\"weif\":\"10031-1(1.5)\"," + branchManifestJson(xmlBranch)
            + ",\"producer\":\"UOTP converter\",\"mode\":\"preserve\""
            + ",\"beacon\":\"absent-declared-original-bytes\""
            + ",\"irGranularity\":\"page-level-declared\""
            + ",\"sourceLength\":" + srcPdf.length
            + ",\"sourceSha256\":\"" + sha256(srcPdf) + "\""
            + ",\"sha256\":{" + partsShaJson(parts) + "}"
            + integrityJson(srcPdf, parts, sha256(fb), true) + "}";
        parts.put("META-INF/manifest.json", man.getBytes(UTF8));
        return cat(srcPdf, MAGIC, zipParts(parts, xref));
    }
}
