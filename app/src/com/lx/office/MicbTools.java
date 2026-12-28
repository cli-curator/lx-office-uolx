package com.lx.office;
import java.io.*;
import java.security.SecureRandom;
import java.util.*;
import java.util.zip.*;
import javax.crypto.*;
import javax.crypto.spec.*;

/** .micb 加密包(与 同类工具 / companion tool micb 格式一致,纯 Java 桌面可测):
 *  MICB 01 01 + u32le 包头长 + 包头 JSON(salt/iter) + u32le 条目表长 + 条目表 JSON
 *  + 逐条密文。PBKDF2-HmacSHA256 210000 次派生 AES-256-GCM,每条独立 IV,
 *  AAD=包头字节+条目名,内层=u32le 元数据长+元数据 JSON(sha256)+gzip 载荷。
 *  文件加密防逆向解析:无口令只能看到包头与条目名,正文与 IR 全在密文里。 */
final class MicbTools {
    static final int ITER = 210000;

    static byte[] pack(LinkedHashMap<String,byte[]> files, String password, String title) throws Exception {
        if (password == null || password.length() < 12)
            throw new Exception("micb 口令至少 12 位(弱口令硬闸,钥匙比算法重要)");
        SecureRandom rnd = new SecureRandom();
        byte[] salt = new byte[16]; rnd.nextBytes(salt);
        String now = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.000'Z'", Locale.US)
            .format(new Date());
        String head = "{\"format\":\"micb\",\"version\":1,\"created\":\"" + now
            + "\",\"keyMode\":\"pass\",\"cipher\":\"AES-256-GCM\",\"kdf\":\"PBKDF2-SHA256\",\"iter\":" + ITER
            + ",\"salt\":\"" + b64(salt) + "\",\"title\":\"" + CodeTools.esc(title)
            + "\",\"author\":\"\",\"summary\":\"\",\"tags\":[],\"category\":\"\",\"entryCount\":"
            + files.size() + ",\"kind\":\"uotx-document\"}";
        byte[] headBytes = head.getBytes(UotxTools.UTF8);
        SecretKeySpec key = derive(password, salt, ITER);
        StringBuilder table = new StringBuilder("[");
        ByteArrayOutputStream cts = new ByteArrayOutputStream();
        boolean first = true;
        for (Map.Entry<String,byte[]> e : files.entrySet()) {
            String name = e.getKey(); byte[] data = e.getValue();
            String ext = name.contains(".") ? name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.US) : "";
            String meta = "{\"name\":\"" + CodeTools.esc(name) + "\",\"path\":\"" + CodeTools.esc(name)
                + "\",\"ext\":\"" + ext + "\",\"mime\":\"application/octet-stream\",\"size\":" + data.length
                + ",\"sha256\":\"" + UotxTools.sha256(data) + "\",\"title\":\"" + CodeTools.esc(title)
                + "\",\"author\":\"\",\"summary\":\"\",\"created\":\"" + now + "\",\"modified\":\"" + now
                + "\",\"encryptedAt\":\"" + now + "\",\"tags\":[],\"category\":\"\",\"note\":\"\",\"source\":\"\""
                + ",\"preview\":{},\"custom\":{\"encoding\":\"gzip\"}}";
            byte[] metaBytes = meta.getBytes(UotxTools.UTF8);
            ByteArrayOutputStream plain = new ByteArrayOutputStream();
            writeU32(plain, metaBytes.length); plain.write(metaBytes);
            GZIPOutputStream gz = new GZIPOutputStream(plain); gz.write(data); gz.close();
            byte[] iv = new byte[12]; rnd.nextBytes(iv);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
            c.updateAAD(aad(headBytes, name));
            byte[] ct = c.doFinal(plain.toByteArray());
            if (!first) table.append(','); first = false;
            table.append("{\"name\":\"").append(CodeTools.esc(name)).append("\",\"path\":\"")
                .append(CodeTools.esc(name)).append("\",\"ext\":\"").append(ext)
                .append("\",\"mime\":\"application/octet-stream\",\"size\":").append(data.length)
                .append(",\"title\":\"").append(CodeTools.esc(title))
                .append("\",\"author\":\"\",\"summary\":\"\",\"created\":\"").append(now)
                .append("\",\"modified\":\"").append(now)
                .append("\",\"tags\":[],\"category\":\"\",\"preview\":{},\"iv\":\"").append(b64(iv))
                .append("\",\"ctSize\":").append(ct.length).append('}');
            cts.write(ct);
        }
        table.append(']');
        byte[] tableBytes = table.toString().getBytes(UotxTools.UTF8);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(new byte[]{'M','I','C','B',1,1});
        writeU32(out, headBytes.length); out.write(headBytes);
        writeU32(out, tableBytes.length); out.write(tableBytes);
        out.write(cts.toByteArray());
        return out.toByteArray();
    }

    static boolean isMicb(byte[] b) {
        return b != null && b.length > 14 && b[0] == 'M' && b[1] == 'I' && b[2] == 'C' && b[3] == 'B' && b[4] == 1;
    }
    /** 解密全部条目;口令错/GCM 验签失败/哈希不符一律抛错,不产半成品。 */
    static LinkedHashMap<String,byte[]> unpack(byte[] bundle, String password) throws Exception {
        if (!isMicb(bundle)) throw new Exception("不是 .micb 文件(魔数/版本不符)");
        int p = 6;
        int hlen = u32(bundle, p); p += 4;
        if (hlen <= 0 || p + hlen > bundle.length) throw new Exception("micb 包头截断");
        byte[] headBytes = Arrays.copyOfRange(bundle, p, p + hlen); p += hlen;
        Map<String,Object> head = CodeTools.asObj(
            new CodeTools.Json(new String(headBytes, UotxTools.UTF8)).parse(), "micb 包头");
        byte[] salt = unb64(CodeTools.str(head, "salt", ""));
        int iter = (int)CodeTools.num(head, "iter", ITER);
        if (salt.length == 0 || iter < 10000) throw new Exception("micb 包头 salt/iter 不合理");
        SecretKeySpec key = derive(password, salt, iter);
        int tlen = u32(bundle, p); p += 4;
        if (tlen <= 0 || p + tlen > bundle.length) throw new Exception("micb 条目表截断");
        List<Object> table = CodeTools.asArr(
            new CodeTools.Json(new String(bundle, p, tlen, UotxTools.UTF8)).parse(), "micb 条目表");
        p += tlen;
        LinkedHashMap<String,byte[]> out = new LinkedHashMap<String,byte[]>();
        for (Object ev : table) {
            Map<String,Object> e = CodeTools.asObj(ev, "micb 条目");
            String name = CodeTools.str(e, "name", "");
            int ctSize = (int)CodeTools.num(e, "ctSize", -1);
            byte[] iv = unb64(CodeTools.str(e, "iv", ""));
            if (name.length() == 0 || ctSize <= 0 || p + ctSize > bundle.length || iv.length != 12)
                throw new Exception("micb 条目损坏: " + name);
            byte[] ct = Arrays.copyOfRange(bundle, p, p + ctSize); p += ctSize;
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
            c.updateAAD(aad(headBytes, name));
            byte[] plain;
            try { plain = c.doFinal(ct); }
            catch (AEADBadTagException ex) { throw new Exception("micb 口令不对或文件被篡改(GCM 验签失败)"); }
            int mlen = u32(plain, 0);
            if (mlen <= 0 || 4 + mlen > plain.length) throw new Exception("micb 条目元数据损坏: " + name);
            Map<String,Object> meta = CodeTools.asObj(new CodeTools.Json(
                new String(plain, 4, mlen, UotxTools.UTF8)).parse(), "micb 元数据");
            byte[] payload = Arrays.copyOfRange(plain, 4 + mlen, plain.length);
            byte[] data = payload;
            Object custom = meta.get("custom");
            if (custom instanceof Map && "gzip".equals(((Map<?,?>)custom).get("encoding"))) {
                GZIPInputStream gz = new GZIPInputStream(new ByteArrayInputStream(payload));
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[65536]; int n;
                while ((n = gz.read(buf)) > 0) bos.write(buf, 0, n);
                data = bos.toByteArray();
            }
            String want = CodeTools.str(meta, "sha256", "");
            if (want.length() > 0 && !want.equals(UotxTools.sha256(data)))
                throw new Exception("micb 条目哈希不符: " + name);
            out.put(name, data);
        }
        if (out.isEmpty()) throw new Exception("micb 包里没有条目");
        return out;
    }

    static SecretKeySpec derive(String password, byte[] salt, int iter) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iter, 256);
        byte[] raw = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec).getEncoded();
        return new SecretKeySpec(raw, "AES");
    }
    static byte[] aad(byte[] headBytes, String name) {
        byte[] nb = name.getBytes(UotxTools.UTF8);
        byte[] aad = new byte[headBytes.length + nb.length];
        System.arraycopy(headBytes, 0, aad, 0, headBytes.length);
        System.arraycopy(nb, 0, aad, headBytes.length, nb.length);
        return aad; }
    static void writeU32(OutputStream o, int v) throws Exception {
        o.write(v & 0xff); o.write((v >> 8) & 0xff); o.write((v >> 16) & 0xff); o.write((v >> 24) & 0xff); }
    static int u32(byte[] b, int p) {
        return (b[p] & 0xff) | ((b[p+1] & 0xff) << 8) | ((b[p+2] & 0xff) << 16) | ((b[p+3] & 0xff) << 24); }
    static final String B64 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
    static String b64(byte[] b) { StringBuilder s = new StringBuilder();
        for (int i = 0; i < b.length; i += 3) {
            int n = Math.min(3, b.length - i);
            int v = (b[i] & 0xff) << 16 | (n > 1 ? (b[i+1] & 0xff) << 8 : 0) | (n > 2 ? b[i+2] & 0xff : 0);
            s.append(B64.charAt((v >> 18) & 63)).append(B64.charAt((v >> 12) & 63));
            s.append(n > 1 ? B64.charAt((v >> 6) & 63) : '=');
            s.append(n > 2 ? B64.charAt(v & 63) : '='); }
        return s.toString(); }
    static byte[] unb64(String s) {
        ByteArrayOutputStream o = new ByteArrayOutputStream(); int v = 0, bits = 0;
        for (int i = 0; i < s.length(); i++) { char c = s.charAt(i);
            if (c == '=') break;
            int d = B64.indexOf(c); if (d < 0) continue;
            v = (v << 6) | d; bits += 6;
            if (bits >= 8) { bits -= 8; o.write((v >> bits) & 0xff); } }
        return o.toByteArray(); }
}
