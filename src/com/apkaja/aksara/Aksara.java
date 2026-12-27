package com.apkaja.aksara;

import java.util.HashMap;
import java.util.Locale;

/**
 * Pure-Java Latin <-> Nusantara script transliteration engine (no Android imports, unit-testable on desktop).
 * Scripts: Javanese, Balinese, Sundanese, Batak (Toba), Lontara (Buginese).
 */
public final class Aksara {

    public static final int JAWA = 0;
    public static final int BALI = 1;
    public static final int SUNDA = 2;
    public static final int BATAK = 3;
    public static final int LONTARA = 4;

    public static final class Script {
        public final String id;
        public final String label;
        public final String fontAsset;
        public final String note;
        public final String example;
        final HashMap<String, String> cons = new HashMap<String, String>();
        final HashMap<String, String> vowelSign = new HashMap<String, String>();
        final HashMap<String, String> indep = new HashMap<String, String>();
        final HashMap<String, String> coda = new HashMap<String, String>();
        final HashMap<Character, String> revCons = new HashMap<Character, String>();
        final HashMap<Character, String> revIndep = new HashMap<Character, String>();
        final HashMap<Character, String> revSign = new HashMap<Character, String>();
        final HashMap<String, String> signLatin = new HashMap<String, String>();
        final HashMap<Character, String> revCoda = new HashMap<Character, String>();
        String virama = "";
        boolean eFinalTaling = false;
        boolean euVowel = false;
        boolean hasCodaSigns = true;
        String digits = null;

        Script(String id, String label, String fontAsset, String note, String example) {
            this.id = id;
            this.label = label;
            this.fontAsset = fontAsset;
            this.note = note;
            this.example = example;
        }

        void cons(String latin, int cp) {
            cons.put(latin, new String(Character.toChars(cp)));
        }

        void rev(String latin, int cp) {
            revCons.put(Character.valueOf((char) cp), latin);
        }

        void coda(String latin, int cp) {
            String g = new String(Character.toChars(cp));
            coda.put(latin, g);
            revCoda.put(Character.valueOf((char) cp), latin);
        }

        void sign(String key, int cpOrMinus1, int cp2) {
            StringBuilder sb = new StringBuilder();
            if (cpOrMinus1 >= 0) sb.appendCodePoint(cpOrMinus1);
            if (cp2 >= 0) sb.appendCodePoint(cp2);
            vowelSign.put(key, sb.toString());
        }

        void independent(String key, int cp, int cp2) {
            StringBuilder sb = new StringBuilder();
            if (cp >= 0) sb.appendCodePoint(cp);
            if (cp2 >= 0) sb.appendCodePoint(cp2);
            indep.put(key, sb.toString());
        }

        void revSignChar(int cp, String signKey) {
            revSign.put(Character.valueOf((char) cp), signKey);
        }

        void signReads(String signKey, String latin) {
            signLatin.put(signKey, latin);
        }

        void revIndepChar(int cp, String latin) {
            revIndep.put(Character.valueOf((char) cp), latin);
        }
    }

    private static Script[] scripts;

    public static synchronized Script[] scripts() {
        if (scripts == null) scripts = build();
        return scripts;
    }

    public static Script script(int idx) {
        Script[] s = scripts();
        if (idx < 0 || idx >= s.length) idx = 0;
        return s[idx];
    }

    private static Script[] build() {
        Script[] all = new Script[5];

        // ================= JAWA =================
        {
            Script s = new Script("jawa", "Jawa", "fonts/NotoSansJavanese.ttf",
                    "Aksara Jawa (Hanacaraka) memakai pasangan untuk gugus konsonan serta tanda cecak (ng), layar (r), dan wignyan (h) untuk konsonan mati. Huruf e di akhir kata ditulis taling (é), di tengah kata pepet (e).",
                    "ibu tuku sate");
            s.cons("k", 0xA98F); s.cons("g", 0xA992); s.cons("ng", 0xA994); s.cons("c", 0xA995);
            s.cons("j", 0xA997); s.cons("ny", 0xA99A); s.cons("t", 0xA9A0); s.cons("d", 0xA9A2);
            s.cons("n", 0xA9A4); s.cons("p", 0xA9A5); s.cons("b", 0xA9A7); s.cons("m", 0xA9A9);
            s.cons("y", 0xA9AA); s.cons("r", 0xA9AB); s.cons("l", 0xA9AD); s.cons("w", 0xA9AE);
            s.cons("s", 0xA9B1); s.cons("h", 0xA9B2);
            // murda / serapan
            s.cons("th", 0xA99B); s.cons("dh", 0xA99D); s.cons("sy", 0xA9AF); s.cons("kh", 0xA991);
            s.cons("f", 0xA9A5); s.cons("v", 0xA9A5); s.cons("z", 0xA997); s.cons("q", 0xA98F); s.cons("x", 0xA9B1);
            s.rev("k", 0xA98F); s.rev("g", 0xA992); s.rev("ng", 0xA994); s.rev("c", 0xA995);
            s.rev("j", 0xA997); s.rev("ny", 0xA99A); s.rev("t", 0xA9A0); s.rev("d", 0xA9A2);
            s.rev("n", 0xA9A4); s.rev("p", 0xA9A5); s.rev("b", 0xA9A7); s.rev("m", 0xA9A9);
            s.rev("y", 0xA9AA); s.rev("r", 0xA9AB); s.rev("l", 0xA9AD); s.rev("w", 0xA9AE);
            s.rev("s", 0xA9B1); s.rev("h", 0xA9B2);
            s.rev("th", 0xA99B); s.rev("dh", 0xA99D); s.rev("sy", 0xA9AF); s.rev("kh", 0xA991);
            s.vowelSign.put("a", "");
            s.sign("i", 0xA9B6, -1);
            s.sign("u", 0xA9B8, -1);
            s.sign("e", 0xA9BC, -1);       // pepet
            s.sign("é", 0xA9BA, -1);       // taling
            s.sign("ê", 0xA9BC, -1);
            s.sign("eu", 0xA9BC, -1);
            s.sign("o", 0xA9BA, 0xA9B4);   // taling + tarung
            s.independent("a", 0xA984, -1);
            s.independent("i", 0xA986, -1);
            s.independent("u", 0xA988, -1);
            s.independent("e", 0xA984, 0xA9BC);
            s.independent("é", 0xA98C, -1);
            s.independent("ê", 0xA984, 0xA9BC);
            s.independent("eu", 0xA984, 0xA9BC);
            s.independent("o", 0xA98E, -1);
            s.revSignChar(0xA9B6, "i");
            s.revSignChar(0xA9B8, "u");
            s.revSignChar(0xA9BC, "e");
            s.revSignChar(0xA9BA, "taling");
            s.revSignChar(0xA9B4, "tarung");
            s.signReads("i", "i"); s.signReads("u", "u"); s.signReads("e", "e");
            s.signReads("taling", "e"); s.signReads("tarung", "a"); s.signReads("taling+tarung", "o");
            s.revIndepChar(0xA984, "a"); s.revIndepChar(0xA986, "i"); s.revIndepChar(0xA988, "u");
            s.revIndepChar(0xA98C, "e"); s.revIndepChar(0xA98E, "o");
            s.virama = "\uA9C0";
            s.coda("ng", 0xA981); s.coda("r", 0xA982); s.coda("h", 0xA983);
            s.eFinalTaling = true;
            s.digits = range(0xA9D0);
            all[JAWA] = s;
        }

        // ================= BALI =================
        {
            Script s = new Script("bali", "Bali", "fonts/NotoSansBalinese.ttf",
                    "Aksara Bali memakai gantungan (adeg-adeg) untuk gugus konsonan serta tanda cecek (ng), surang (r), dan bisah (h) untuk konsonan mati. Huruf e di akhir kata ditulis taling, di tengah kata pepet.",
                    "om swastiastu");
            s.cons("k", 0x1B13); s.cons("g", 0x1B15); s.cons("ng", 0x1B17); s.cons("c", 0x1B18);
            s.cons("j", 0x1B1A); s.cons("ny", 0x1B1C); s.cons("t", 0x1B22); s.cons("d", 0x1B24);
            s.cons("n", 0x1B26); s.cons("p", 0x1B27); s.cons("b", 0x1B29); s.cons("m", 0x1B2B);
            s.cons("y", 0x1B2C); s.cons("r", 0x1B2D); s.cons("l", 0x1B2E); s.cons("w", 0x1B2F);
            s.cons("s", 0x1B32); s.cons("h", 0x1B33);
            s.cons("th", 0x1B1D); s.cons("dh", 0x1B1F); s.cons("sy", 0x1B30); s.cons("kh", 0x1B14);
            s.cons("f", 0x1B27); s.cons("v", 0x1B27); s.cons("z", 0x1B1A); s.cons("q", 0x1B13); s.cons("x", 0x1B32);
            s.rev("k", 0x1B13); s.rev("g", 0x1B15); s.rev("ng", 0x1B17); s.rev("c", 0x1B18);
            s.rev("j", 0x1B1A); s.rev("ny", 0x1B1C); s.rev("t", 0x1B22); s.rev("d", 0x1B24);
            s.rev("n", 0x1B26); s.rev("p", 0x1B27); s.rev("b", 0x1B29); s.rev("m", 0x1B2B);
            s.rev("y", 0x1B2C); s.rev("r", 0x1B2D); s.rev("l", 0x1B2E); s.rev("w", 0x1B2F);
            s.rev("s", 0x1B32); s.rev("h", 0x1B33);
            s.rev("th", 0x1B1D); s.rev("dh", 0x1B1F); s.rev("sy", 0x1B30); s.rev("kh", 0x1B14);
            s.vowelSign.put("a", "");
            s.sign("i", 0x1B36, -1);
            s.sign("u", 0x1B38, -1);
            s.sign("e", 0x1B42, -1);
            s.sign("é", 0x1B3E, -1);
            s.sign("ê", 0x1B42, -1);
            s.sign("eu", 0x1B42, -1);
            s.sign("o", 0x1B3E, 0x1B35);
            s.independent("a", 0x1B05, -1);
            s.independent("i", 0x1B07, -1);
            s.independent("u", 0x1B09, -1);
            s.independent("e", 0x1B05, 0x1B42);
            s.independent("é", 0x1B0F, -1);
            s.independent("ê", 0x1B05, 0x1B42);
            s.independent("eu", 0x1B05, 0x1B42);
            s.independent("o", 0x1B11, -1);
            s.revSignChar(0x1B36, "i");
            s.revSignChar(0x1B38, "u");
            s.revSignChar(0x1B42, "e");
            s.revSignChar(0x1B3E, "taling");
            s.revSignChar(0x1B35, "tedung");
            s.revSignChar(0x1B40, "taling+tedung"); // TALING TEDUNG (precomposed)
            s.revSignChar(0x1B43, "e");             // PEPET TEDUNG
            s.signReads("i", "i"); s.signReads("u", "u"); s.signReads("e", "e");
            s.signReads("taling", "e"); s.signReads("tedung", "a"); s.signReads("taling+tedung", "o");
            s.revIndepChar(0x1B05, "a"); s.revIndepChar(0x1B07, "i"); s.revIndepChar(0x1B09, "u");
            s.revIndepChar(0x1B0F, "e"); s.revIndepChar(0x1B11, "o");
            s.virama = "\u1B44";
            s.coda("ng", 0x1B02); s.coda("r", 0x1B03); s.coda("h", 0x1B04);
            s.eFinalTaling = true;
            s.digits = range(0x1B50);
            all[BALI] = s;
        }

        // ================= SUNDA =================
        {
            Script s = new Script("sunda", "Sunda", "fonts/NotoSansSundanese.ttf",
                    "Aksara Sunda memakai pamaeh untuk konsonan mati serta panyecek (ng), panglayar (r), pangwisad (h). Vokal: a, i, u, e (pamepet), é (panaelaeng), eu (paneuleung), o (panolong).",
                    "wilujeng sumping");
            s.cons("k", 0x1B8A); s.cons("g", 0x1B8C); s.cons("ng", 0x1B8D); s.cons("c", 0x1B8E);
            s.cons("j", 0x1B8F); s.cons("ny", 0x1B91); s.cons("t", 0x1B92); s.cons("d", 0x1B93);
            s.cons("n", 0x1B94); s.cons("p", 0x1B95); s.cons("b", 0x1B98); s.cons("m", 0x1B99);
            s.cons("y", 0x1B9A); s.cons("r", 0x1B9B); s.cons("l", 0x1B9C); s.cons("w", 0x1B9D);
            s.cons("s", 0x1B9E); s.cons("h", 0x1BA0);
            s.cons("f", 0x1B96); s.cons("v", 0x1B97); s.cons("z", 0x1B90); s.cons("q", 0x1B8B);
            s.cons("x", 0x1B9F); s.cons("kh", 0x1BAE); s.cons("sy", 0x1BAF);
            s.rev("k", 0x1B8A); s.rev("g", 0x1B8C); s.rev("ng", 0x1B8D); s.rev("c", 0x1B8E);
            s.rev("j", 0x1B8F); s.rev("ny", 0x1B91); s.rev("t", 0x1B92); s.rev("d", 0x1B93);
            s.rev("n", 0x1B94); s.rev("p", 0x1B95); s.rev("b", 0x1B98); s.rev("m", 0x1B99);
            s.rev("y", 0x1B9A); s.rev("r", 0x1B9B); s.rev("l", 0x1B9C); s.rev("w", 0x1B9D);
            s.rev("s", 0x1B9E); s.rev("h", 0x1BA0);
            s.rev("f", 0x1B96); s.rev("v", 0x1B97); s.rev("z", 0x1B90); s.rev("q", 0x1B8B);
            s.rev("x", 0x1B9F); s.rev("kh", 0x1BAE); s.rev("sy", 0x1BAF);
            s.vowelSign.put("a", "");
            s.sign("i", -1, -1); s.vowelSign.put("i", "\u1BA4");
            s.vowelSign.put("u", "\u1BA5");
            s.vowelSign.put("é", "\u1BA6");
            s.vowelSign.put("o", "\u1BA7");
            s.vowelSign.put("e", "\u1BA8");
            s.vowelSign.put("ê", "\u1BA8");
            s.vowelSign.put("eu", "\u1BA9");
            s.independent("a", 0x1B83, -1);
            s.independent("i", 0x1B84, -1);
            s.independent("u", 0x1B85, -1);
            s.independent("é", 0x1B86, -1);
            s.independent("o", 0x1B87, -1);
            s.independent("e", 0x1B88, -1);
            s.independent("ê", 0x1B88, -1);
            s.independent("eu", 0x1B89, -1);
            s.revSignChar(0x1BA4, "i");
            s.revSignChar(0x1BA5, "u");
            s.revSignChar(0x1BA6, "é");
            s.revSignChar(0x1BA7, "o");
            s.revSignChar(0x1BA8, "e");
            s.revSignChar(0x1BA9, "eu");
            s.signReads("i", "i"); s.signReads("u", "u"); s.signReads("é", "é"); s.signReads("o", "o");
            s.signReads("e", "e"); s.signReads("eu", "eu");
            s.revIndepChar(0x1B83, "a"); s.revIndepChar(0x1B84, "i"); s.revIndepChar(0x1B85, "u");
            s.revIndepChar(0x1B86, "é"); s.revIndepChar(0x1B87, "o"); s.revIndepChar(0x1B88, "e"); s.revIndepChar(0x1B89, "eu");
            s.virama = "\u1BAA";
            s.coda("ng", 0x1B80); s.coda("r", 0x1B81); s.coda("h", 0x1B82);
            s.euVowel = true;
            s.digits = range(0x1BB0);
            all[SUNDA] = s;
        }

        // ================= BATAK (Toba) =================
        {
            Script s = new Script("batak", "Batak", "fonts/NotoSansBatak.ttf",
                    "Surat Batak (varian Toba) memakai pangolat untuk konsonan mati, serta tanda ng dan h. Surat Batak tidak punya huruf ka asli: bunyi /k/ ditulis dengan ha (ᯂ).",
                    "horas");
            s.cons("k", 0x1BC2); s.cons("g", 0x1BCE); s.cons("ng", 0x1BDD); s.cons("c", 0x1BE1);
            s.cons("j", 0x1BD0); s.cons("ny", 0x1BE0); s.cons("t", 0x1BD6); s.cons("d", 0x1BD1);
            s.cons("n", 0x1BC9); s.cons("p", 0x1BC7); s.cons("b", 0x1BC5); s.cons("m", 0x1BD4);
            s.cons("y", 0x1BDB); s.cons("r", 0x1BD2); s.cons("l", 0x1BDE); s.cons("w", 0x1BCB);
            s.cons("s", 0x1BD8); s.cons("h", 0x1BC2);
            s.cons("f", 0x1BC7); s.cons("v", 0x1BCB); s.cons("z", 0x1BD0); s.cons("q", 0x1BC2); s.cons("x", 0x1BD8);
            s.rev("h", 0x1BC2); s.rev("b", 0x1BC5); s.rev("p", 0x1BC7); s.rev("n", 0x1BC9);
            s.rev("w", 0x1BCB); s.rev("g", 0x1BCE); s.rev("j", 0x1BD0); s.rev("d", 0x1BD1);
            s.rev("r", 0x1BD2); s.rev("m", 0x1BD4); s.rev("t", 0x1BD6); s.rev("s", 0x1BD8);
            s.rev("y", 0x1BDB); s.rev("ng", 0x1BDD); s.rev("l", 0x1BDE); s.rev("ny", 0x1BE0);
            s.rev("c", 0x1BE1); s.rev("nd", 0x1BE2); s.rev("mb", 0x1BE3);
            s.vowelSign.put("a", "");
            s.vowelSign.put("e", "\u1BE7");
            s.vowelSign.put("é", "\u1BE7");
            s.vowelSign.put("ê", "\u1BE7");
            s.vowelSign.put("eu", "\u1BE7");
            s.vowelSign.put("i", "\u1BEA");
            s.vowelSign.put("o", "\u1BEC");
            s.vowelSign.put("u", "\u1BEE");
            s.independent("a", 0x1BC0, -1);
            s.independent("i", 0x1BE4, -1);
            s.independent("u", 0x1BE5, -1);
            s.independent("e", 0x1BC0, 0x1BE7);
            s.independent("é", 0x1BC0, 0x1BE7);
            s.independent("ê", 0x1BC0, 0x1BE7);
            s.independent("eu", 0x1BC0, 0x1BE7);
            s.independent("o", 0x1BC0, 0x1BEC);
            s.revSignChar(0x1BE7, "e");
            s.revSignChar(0x1BEA, "i");
            s.revSignChar(0x1BEC, "o");
            s.revSignChar(0x1BEE, "u");
            s.signReads("e", "e"); s.signReads("i", "i"); s.signReads("o", "o"); s.signReads("u", "u");
            s.revIndepChar(0x1BC0, "a"); s.revIndepChar(0x1BE4, "i"); s.revIndepChar(0x1BE5, "u");
            s.virama = "\u1BF2";
            s.coda("ng", 0x1BF0); s.coda("h", 0x1BF1);
            all[BATAK] = s;
        }

        // ================= LONTARA (Bugis) =================
        {
            Script s = new Script("lontara", "Lontara", "fonts/NotoSansBuginese.ttf",
                    "Aksara Lontara (Bugis) tidak punya tanda virama: konsonan mati di akhir suku kata tidak ditulis. Vokal di awal kata memakai huruf a (ᨕ) ditambah tanda vokal.",
                    "lontara");
            s.cons("k", 0x1A00); s.cons("g", 0x1A01); s.cons("ng", 0x1A02); s.cons("c", 0x1A0C);
            s.cons("j", 0x1A0D); s.cons("ny", 0x1A0E); s.cons("t", 0x1A08); s.cons("d", 0x1A09);
            s.cons("n", 0x1A0A); s.cons("p", 0x1A04); s.cons("b", 0x1A05); s.cons("m", 0x1A06);
            s.cons("y", 0x1A10); s.cons("r", 0x1A11); s.cons("l", 0x1A12); s.cons("w", 0x1A13);
            s.cons("s", 0x1A14); s.cons("h", 0x1A16);
            s.cons("v", 0x1A13); s.cons("f", 0x1A04); s.cons("z", 0x1A0D); s.cons("q", 0x1A00); s.cons("x", 0x1A14);
            s.rev("k", 0x1A00); s.rev("g", 0x1A01); s.rev("ng", 0x1A02); s.rev("p", 0x1A04);
            s.rev("b", 0x1A05); s.rev("m", 0x1A06); s.rev("t", 0x1A08); s.rev("d", 0x1A09);
            s.rev("n", 0x1A0A); s.rev("c", 0x1A0C); s.rev("j", 0x1A0D); s.rev("ny", 0x1A0E);
            s.rev("y", 0x1A10); s.rev("r", 0x1A11); s.rev("l", 0x1A12); s.rev("w", 0x1A13);
            s.rev("s", 0x1A14); s.rev("h", 0x1A16);
            s.vowelSign.put("a", "");
            s.vowelSign.put("i", "\u1A17");
            s.vowelSign.put("u", "\u1A18");
            s.vowelSign.put("e", "\u1A19");
            s.vowelSign.put("é", "\u1A19");
            s.vowelSign.put("ê", "\u1A19");
            s.vowelSign.put("o", "\u1A1A");
            s.vowelSign.put("eu", "\u1A1B");
            s.independent("a", 0x1A15, -1);
            s.independent("i", 0x1A15, 0x1A17);
            s.independent("u", 0x1A15, 0x1A18);
            s.independent("e", 0x1A15, 0x1A19);
            s.independent("é", 0x1A15, 0x1A19);
            s.independent("ê", 0x1A15, 0x1A19);
            s.independent("o", 0x1A15, 0x1A1A);
            s.independent("eu", 0x1A15, 0x1A1B);
            s.revSignChar(0x1A17, "i");
            s.revSignChar(0x1A18, "u");
            s.revSignChar(0x1A19, "e");
            s.revSignChar(0x1A1A, "o");
            s.revSignChar(0x1A1B, "eu");
            s.signReads("i", "i"); s.signReads("u", "u"); s.signReads("e", "e");
            s.signReads("o", "o"); s.signReads("eu", "eu");
            s.revIndepChar(0x1A15, "a");
            s.virama = "";
            s.hasCodaSigns = false;
            all[LONTARA] = s;
        }
        return all;
    }

    private static String range(int start) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) sb.appendCodePoint(start + i);
        return sb.toString();
    }

    // ---------------------------------------------------------------- forward

    private static boolean isLatinLetter(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }

    /** Length (1 or 2) of a Latin vowel starting at i, 0 if none. */
    private static int vowelLen(String w, int i, Script sc) {
        if (i >= w.length()) return 0;
        char c = w.charAt(i);
        if (c == 'a' || c == 'i' || c == 'u' || c == 'o') return 1;
        if (c == 'é' || c == 'è') return 1;
        if (c == 'ê' || c == 'ě' || c == 'ë') return 1;
        if (c == 'e') {
            if (sc.euVowel && i + 1 < w.length() && w.charAt(i + 1) == 'u') return 2;
            return 1;
        }
        return 0;
    }

    private static String vowelKey(String w, int i, int len, Script sc) {
        char c = w.charAt(i);
        if (len == 2) return "eu";
        if (c == 'a' || c == 'i' || c == 'u' || c == 'o') return String.valueOf(c);
        if (c == 'é' || c == 'è') return "é";
        if (c == 'ê' || c == 'ě' || c == 'ë') return "ê";
        if (c == 'e') {
            if (sc.eFinalTaling) {
                boolean wordEnd = (i + 1 >= w.length()) || !isLatinLetter(w.charAt(i + 1));
                return wordEnd ? "é" : "e";
            }
            return "e";
        }
        return "a";
    }

    public static String fromLatin(String input, Script sc) {
        if (input == null) return "";
        String w = input.toLowerCase(Locale.ROOT);
        StringBuilder out = new StringBuilder();
        int n = w.length();
        int i = 0;
        while (i < n) {
            char c = w.charAt(i);
            if (c >= '0' && c <= '9') {
                if (sc.digits != null) out.append(sc.digits.charAt(c - '0'));
                else out.append(c);
                i++;
                continue;
            }
            int vl = vowelLen(w, i, sc);
            if (vl > 0) {
                String vk = vowelKey(w, i, vl, sc);
                String g = sc.indep.get(vk);
                out.append(g != null ? g : String.valueOf(c));
                i += vl;
                continue;
            }
            if (isLatinLetter(c)) {
                // consonant? try 2-char digraph first
                String cons = null;
                int clen = 0;
                if (i + 1 < n) {
                    String two = w.substring(i, i + 2);
                    if (sc.cons.containsKey(two)) { cons = two; clen = 2; }
                }
                if (cons == null) {
                    String one = String.valueOf(c);
                    if (sc.cons.containsKey(one)) { cons = one; clen = 1; }
                }
                if (cons == null) {
                    // unsupported Latin letter -> keep as is
                    out.append(c);
                    i++;
                    continue;
                }
                i += clen;
                int vl2 = vowelLen(w, i, sc);
                if (vl2 > 0) {
                    out.append(sc.cons.get(cons));
                    String vk = vowelKey(w, i, vl2, sc);
                    String sg = sc.vowelSign.get(vk);
                    if (sg != null) out.append(sg);
                    i += vl2;
                } else {
                    // coda consonant
                    String cs = sc.coda.get(cons);
                    if (cs != null) {
                        // cecak / layar / wignyan (and Balinese/Sundanese/Batak equivalents)
                        // attach to the PREVIOUS syllable; no consonant letter is written
                        out.append(cs);
                    } else {
                        out.append(sc.cons.get(cons));
                        if (sc.virama != null && sc.virama.length() > 0) out.append(sc.virama);
                    }
                }
                continue;
            }
            // whitespace / punctuation / anything else: pass through
            out.append(c);
            i++;
        }
        return out.toString();
    }

    // ---------------------------------------------------------------- reverse

    public static String toLatin(String input, Script sc) {
        if (input == null) return "";
        StringBuilder out = new StringBuilder();
        int n = input.length();
        int i = 0;
        while (i < n) {
            char c = input.charAt(i);
            if (c == ' ' || c == '\n' || c == '\t' || c == '\r') { out.append(c); i++; continue; }
            if (c >= '0' && c <= '9') { out.append(c); i++; continue; }
            if (isLatinLetter(c)) { out.append(c); i++; continue; }
            if (sc.digits != null) {
                int di = sc.digits.indexOf(c);
                if (di >= 0) { out.append((char) ('0' + di)); i++; continue; }
            }
            if (sc.virama != null && sc.virama.length() == 1 && c == sc.virama.charAt(0)) { i++; continue; }
            String ind = sc.revIndep.get(Character.valueOf(c));
            String con = sc.revCons.get(Character.valueOf(c));
            if (ind == null && con == null) {
                // symbol / punctuation / unknown glyph: pass through
                out.append(c);
                i++;
                continue;
            }
            i++;
            // collect following vowel signs
            StringBuilder signKey = new StringBuilder();
            while (i < n) {
                String sk = sc.revSign.get(Character.valueOf(input.charAt(i)));
                if (sk == null) break;
                if (signKey.length() > 0) signKey.append('+');
                signKey.append(sk);
                i++;
                continue;
            }
            String vowel;
            if (signKey.length() == 0) {
                vowel = "a";
            } else {
                String v = sc.signLatin.get(signKey.toString());
                if (v == null) {
                    // unknown combo: take the first part that resolves
                    String first = signKey.toString().split("\\+")[0];
                    v = sc.signLatin.get(first);
                }
                vowel = (v != null) ? v : "a";
            }
            // coda sign
            String codaLat = "";
            if (i < n) {
                String cd = sc.revCoda.get(Character.valueOf(input.charAt(i)));
                if (cd != null) { codaLat = cd; i++; }
            }
            boolean dead = false;
            if (i < n && sc.virama != null && sc.virama.length() == 1 && input.charAt(i) == sc.virama.charAt(0)) {
                dead = true;
                i++;
            }
            if (ind != null) {
                // independent vowel letter (or Lontara 'a' carrier)
                if (signKey.length() == 0) vowel = ind;
                out.append(vowel);
                out.append(codaLat);
            } else if (dead) {
                out.append(con);
                out.append(codaLat);
            } else if (codaLat.length() > 0) {
                // base + coda sign (cecak/layar/wignyan...): inherent vowel drops when
                // the coda sign equals the consonant itself (NGA+CECAK = -ng, RA+LAYAR = -r)
                out.append(con);
                if (!con.equals(codaLat)) out.append(vowel);
                out.append(codaLat);
            } else {
                out.append(con);
                out.append(vowel);
            }
        }
        return out.toString();
    }
}