package com.lx.office;

import java.io.ByteArrayOutputStream;

/**
 * 可控色度采样的 baseline JPEG 编码器(纯 Java,无 Android 依赖,可桌面测)。
 * Android Bitmap.compress 不暴露采样控制,故自写:273ppi 档真 4:2:2(Y 2x1),
 * 257ppi 档 4:2:0(Y 2x2),246ppi 档色度可选 4:4:4 无降采样(Y 1x1,默认)
 * 或 4:4:0(Y 1x2,水平色度不降、垂直色度减半,盒平均)。
 * 标准 Annex K 量化表与 Huffman 表,Q 按 IJG 缩放。
 */
final class JpegEnc {
    private JpegEnc() {}

    static final int[] QLUM = {
        16,11,10,16,24,40,51,61, 12,12,14,19,26,58,60,55,
        14,13,16,24,40,57,69,56, 14,17,22,29,51,87,80,62,
        18,22,37,56,68,109,103,77, 24,35,55,64,81,104,113,92,
        49,64,78,87,103,121,120,101, 72,92,95,98,112,100,103,99};
    static final int[] QCHR = {
        17,18,24,47,99,99,99,99, 18,21,26,66,99,99,99,99,
        24,26,56,99,99,99,99,99, 47,66,99,99,99,99,99,99,
        99,99,99,99,99,99,99,99, 99,99,99,99,99,99,99,99,
        99,99,99,99,99,99,99,99, 99,99,99,99,99,99,99,99};
    static final int[] ZIG = {
        0,1,8,16,9,2,3,10, 17,24,32,25,18,11,4,5,
        12,19,26,33,40,48,41,34, 27,20,13,6,7,14,21,28,
        35,42,49,56,57,50,43,36, 29,22,15,23,30,37,44,51,
        58,59,52,45,38,31,39,46, 53,60,61,54,47,55,62,63};
    // 标准 Huffman:bits[16] + vals
    static final int[][] DC_L_BITS = {{0,1,5,1,1,1,1,1,1,0,0,0,0,0,0,0}};
    static final int[] DC_L_VALS = {0,1,2,3,4,5,6,7,8,9,10,11};
    static final int[] DC_C_BITS = {0,3,1,1,1,1,1,1,1,1,1,0,0,0,0,0};
    static final int[] DC_C_VALS = {0,1,2,3,4,5,6,7,8,9,10,11};
    static final int[] AC_L_BITS = {0,2,1,3,3,2,4,3,5,5,4,4,0,0,1,0x7d};
    static final int[] AC_L_VALS = {
        0x01,0x02,0x03,0x00,0x04,0x11,0x05,0x12,0x21,0x31,0x41,0x06,0x13,0x51,0x61,0x07,
        0x22,0x71,0x14,0x32,0x81,0x91,0xa1,0x08,0x23,0x42,0xb1,0xc1,0x15,0x52,0xd1,0xf0,
        0x24,0x33,0x62,0x72,0x82,0x09,0x0a,0x16,0x17,0x18,0x19,0x1a,0x25,0x26,0x27,0x28,
        0x29,0x2a,0x34,0x35,0x36,0x37,0x38,0x39,0x3a,0x43,0x44,0x45,0x46,0x47,0x48,0x49,
        0x4a,0x53,0x54,0x55,0x56,0x57,0x58,0x59,0x5a,0x63,0x64,0x65,0x66,0x67,0x68,0x69,
        0x6a,0x73,0x74,0x75,0x76,0x77,0x78,0x79,0x7a,0x83,0x84,0x85,0x86,0x87,0x88,0x89,
        0x8a,0x92,0x93,0x94,0x95,0x96,0x97,0x98,0x99,0x9a,0xa2,0xa3,0xa4,0xa5,0xa6,0xa7,
        0xa8,0xa9,0xaa,0xb2,0xb3,0xb4,0xb5,0xb6,0xb7,0xb8,0xb9,0xba,0xc2,0xc3,0xc4,0xc5,
        0xc6,0xc7,0xc8,0xc9,0xca,0xd2,0xd3,0xd4,0xd5,0xd6,0xd7,0xd8,0xd9,0xda,0xe1,0xe2,
        0xe3,0xe4,0xe5,0xe6,0xe7,0xe8,0xe9,0xea,0xf1,0xf2,0xf3,0xf4,0xf5,0xf6,0xf7,0xf8,
        0xf9,0xfa};
    static final int[] AC_C_BITS = {0,2,1,2,4,4,3,4,7,5,4,4,0,1,2,0x77};
    static final int[] AC_C_VALS = {
        0x00,0x01,0x02,0x03,0x11,0x04,0x05,0x21,0x31,0x06,0x12,0x41,0x51,0x07,0x61,0x71,
        0x13,0x22,0x32,0x81,0x08,0x14,0x42,0x91,0xa1,0xb1,0xc1,0x09,0x23,0x33,0x52,0xf0,
        0x15,0x62,0x72,0xd1,0x0a,0x16,0x24,0x34,0xe1,0x25,0xf1,0x17,0x18,0x19,0x1a,0x26,
        0x27,0x28,0x29,0x2a,0x35,0x36,0x37,0x38,0x39,0x3a,0x43,0x44,0x45,0x46,0x47,0x48,
        0x49,0x4a,0x53,0x54,0x55,0x56,0x57,0x58,0x59,0x5a,0x63,0x64,0x65,0x66,0x67,0x68,
        0x69,0x6a,0x73,0x74,0x75,0x76,0x77,0x78,0x79,0x7a,0x82,0x83,0x84,0x85,0x86,0x87,
        0x88,0x89,0x8a,0x92,0x93,0x94,0x95,0x96,0x97,0x98,0x99,0x9a,0xa2,0xa3,0xa4,0xa5,
        0xa6,0xa7,0xa8,0xa9,0xaa,0xb2,0xb3,0xb4,0xb5,0xb6,0xb7,0xb8,0xb9,0xba,0xc2,0xc3,
        0xc4,0xc5,0xc6,0xc7,0xc8,0xc9,0xca,0xd2,0xd3,0xd4,0xd5,0xd6,0xd7,0xd8,0xd9,0xda,
        0xe2,0xe3,0xe4,0xe5,0xe6,0xe7,0xe8,0xe9,0xea,0xf2,0xf3,0xf4,0xf5,0xf6,0xf7,0xf8,
        0xf9,0xfa};

    static int[] scaleQ(int[] base, int q) {
        q = CoreLogic.clampI(q,1,100);
        int scale = q < 50 ? 5000 / q : 200 - q * 2;
        int[] out = new int[64];
        for (int i = 0; i < 64; i++)
            out[i] = CoreLogic.clampI((base[i] * scale + 50) / 100,1,255);
        return out;
    }

    static final class Huff {
        final int[] code = new int[256], len = new int[256];
        Huff(int[] bits, int[] vals) {
            int c = 0, k = 0;
            for (int l = 1; l <= 16; l++) {
                for (int i = 0; i < bits[l - 1]; i++) {
                    code[vals[k]] = c; len[vals[k]] = l; k++; c++;
                }
                c <<= 1;
            }
        }
    }

    static final class BitW {
        final ByteArrayOutputStream o = new ByteArrayOutputStream();
        int acc = 0, n = 0;
        void put(int code, int len) {
            acc = (acc << len) | (code & ((1 << len) - 1)); n += len;
            while (n >= 8) {
                int b = (acc >> (n - 8)) & 0xFF; o.write(b);
                if (b == 0xFF) o.write(0);
                n -= 8;
            }
            acc &= (1 << n) - 1;
        }
        void flush() { if (n > 0) put((1 << (8 - n)) - 1, 8 - n); }
    }

    static void marker(ByteArrayOutputStream o, int m) { o.write(0xFF); o.write(m); }
    static void u16(ByteArrayOutputStream o, int v) { o.write((v >> 8) & 0xFF); o.write(v & 0xFF); }

    /** argb 像素行优先; yH/yV 为 Y 采样(2,1)=4:2:2 (2,2)=4:2:0 (1,1)=4:4:4 (1,2)=4:4:0 */
    static byte[] encode(int[] argb, int w, int h, int quality, int yH, int yV) {
        int[] ql = scaleQ(QLUM, quality), qc = scaleQ(QCHR, quality);
        // YCbCr 平面(边缘复制补齐到 MCU)
        int mw = yH * 8, mh = yV * 8;
        int pw = ((w + mw - 1) / mw) * mw, ph = ((h + mh - 1) / mh) * mh;
        float[] Y = new float[pw * ph], Cb = new float[pw * ph], Cr = new float[pw * ph];
        for (int y = 0; y < ph; y++) {
            int sy = Math.min(y, h - 1);
            for (int x = 0; x < pw; x++) {
                int sx = Math.min(x, w - 1);
                int p = argb[sy * w + sx];
                int r = (p >> 16) & 0xFF, g = (p >> 8) & 0xFF, b = p & 0xFF;
                int i = y * pw + x;
                Y[i] = 0.299f * r + 0.587f * g + 0.114f * b;
                Cb[i] = -0.168736f * r - 0.331264f * g + 0.5f * b + 128f;
                Cr[i] = 0.5f * r - 0.418688f * g - 0.081312f * b + 128f;
            }
        }
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        marker(o, 0xD8);
        marker(o, 0xE0); u16(o, 16);
        o.write('J'); o.write('F'); o.write('I'); o.write('F'); o.write(0);
        o.write(1); o.write(1); o.write(0); u16(o, 1); u16(o, 1); o.write(0); o.write(0);
        for (int t = 0; t < 2; t++) {
            marker(o, 0xDB); u16(o, 67); o.write(t);
            int[] q = t == 0 ? ql : qc;
            for (int i = 0; i < 64; i++) o.write(q[ZIG[i]]);
        }
        marker(o, 0xC0); u16(o, 17); o.write(8); u16(o, h); u16(o, w); o.write(3);
        o.write(1); o.write((yH << 4) | yV); o.write(0);
        o.write(2); o.write(0x11); o.write(1);
        o.write(3); o.write(0x11); o.write(1);
        int[][][] ht = {{DC_L_BITS[0], DC_L_VALS}, {AC_L_BITS, AC_L_VALS},
                        {DC_C_BITS, DC_C_VALS}, {AC_C_BITS, AC_C_VALS}};
        int[] hcls = {0x00, 0x10, 0x01, 0x11};
        for (int t = 0; t < 4; t++) {
            marker(o, 0xC4); u16(o, 2 + 1 + 16 + ht[t][1].length); o.write(hcls[t]);
            for (int i = 0; i < 16; i++) o.write(ht[t][0][i]);
            for (int v : ht[t][1]) o.write(v);
        }
        marker(o, 0xDA); u16(o, 12); o.write(3);
        o.write(1); o.write(0x00); o.write(2); o.write(0x11); o.write(3); o.write(0x11);
        o.write(0); o.write(63); o.write(0);

        Huff dcL = new Huff(DC_L_BITS[0], DC_L_VALS), acL = new Huff(AC_L_BITS, AC_L_VALS);
        Huff dcC = new Huff(DC_C_BITS, DC_C_VALS), acC = new Huff(AC_C_BITS, AC_C_VALS);
        BitW bw = new BitW();
        int[] pred = {0, 0, 0};
        float[] blk = new float[64];
        for (int my = 0; my < ph; my += mh) {
            for (int mx = 0; mx < pw; mx += mw) {
                for (int by = 0; by < yV; by++)
                    for (int bx = 0; bx < yH; bx++) {
                        sample(Y, pw, mx + bx * 8, my + by * 8, 1, 1, blk);
                        pred[0] = encodeBlock(bw, blk, ql, dcL, acL, pred[0]);
                    }
                sample(Cb, pw, mx, my, yH, yV, blk);
                pred[1] = encodeBlock(bw, blk, qc, dcC, acC, pred[1]);
                sample(Cr, pw, mx, my, yH, yV, blk);
                pred[2] = encodeBlock(bw, blk, qc, dcC, acC, pred[2]);
            }
        }
        bw.flush();
        byte[] scan = bw.o.toByteArray();
        o.write(scan, 0, scan.length);
        marker(o, 0xD9);
        return o.toByteArray();
    }

    /** 从平面取 8x8 块,步长 sx/sy(色度降采样盒平均) */
    static void sample(float[] plane, int pw, int ox, int oy, int sx, int sy, float[] blk) {
        for (int y = 0; y < 8; y++)
            for (int x = 0; x < 8; x++) {
                float s = 0;
                for (int dy = 0; dy < sy; dy++)
                    for (int dx = 0; dx < sx; dx++)
                        s += plane[(oy + y * sy + dy) * pw + ox + x * sx + dx];
                blk[y * 8 + x] = s / (sx * sy) - 128f;
            }
    }

    static final double[][] COS = new double[8][8];
    static {
        for (int u = 0; u < 8; u++)
            for (int x = 0; x < 8; x++)
                COS[u][x] = Math.cos((2 * x + 1) * u * Math.PI / 16);
    }

    static int encodeBlock(BitW bw, float[] blk, int[] q, Huff dc, Huff ac, int pred) {
        // 可分离 DCT:行变换再列变换,预计算余弦表(手机端速度)
        double[] tmp = new double[64];
        for (int y = 0; y < 8; y++)
            for (int u = 0; u < 8; u++) {
                double s = 0;
                for (int x = 0; x < 8; x++) s += blk[y * 8 + x] * COS[u][x];
                tmp[y * 8 + u] = s * (u == 0 ? 0.5 / Math.sqrt(2) : 0.5);
            }
        int[] coef = new int[64];
        for (int v = 0; v < 8; v++) {
            double cv = v == 0 ? 0.5 / Math.sqrt(2) : 0.5;
            for (int u = 0; u < 8; u++) {
                double s = 0;
                for (int y = 0; y < 8; y++) s += tmp[y * 8 + u] * COS[v][y];
                coef[v * 8 + u] = (int) Math.round(cv * s / q[v * 8 + u]);
            }
        }
        int diff = coef[0] - pred;
        int cat = category(diff);
        bw.put(dc.code[cat], dc.len[cat]);
        if (cat > 0) bw.put(diff > 0 ? diff : diff - 1, cat);
        int run = 0;
        for (int i = 1; i < 64; i++) {
            int val = coef[ZIG[i]];
            if (val == 0) { run++; continue; }
            while (run > 15) { bw.put(ac.code[0xF0], ac.len[0xF0]); run -= 16; }
            int c = category(val);
            int sym = (run << 4) | c;
            bw.put(ac.code[sym], ac.len[sym]);
            bw.put(val > 0 ? val : val - 1, c);
            run = 0;
        }
        if (run > 0) bw.put(ac.code[0x00], ac.len[0x00]);
        return coef[0];
    }

    static int category(int v) {
        int a = Math.abs(v), c = 0;
        while (a > 0) { c++; a >>= 1; }
        return c;
    }
}
