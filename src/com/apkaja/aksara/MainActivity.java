package com.apkaja.aksara;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Aksara Nusantara - transliterasi Latin <-> Aksara Jawa, Bali, Sunda, Batak, Lontara.
 * APK Aja (com.apkaja.aksara). Offline, no permissions.
 */
public class MainActivity extends Activity {

    private static final int BG = 0xFF0F0D24;
    private static final int CARD = 0xFF1B1840;
    private static final int ACCENT = 0xFF8E7CFF;
    private static final int GOLD = 0xFFFFD166;
    private static final int TEXT = 0xFFF4F1FF;
    private static final int MUTED = 0xFF9E97C7;

    private Aksara.Script[] scripts;
    private Typeface[] typefaces;
    private int scriptIdx = 0;
    private boolean latinToAksara = true;

    private LinearLayout scriptRow, dirRow;
    private EditText input;
    private TextView output, noteView, exampleBtn;
    private boolean updating = false;

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable round(int fill, int stroke, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(dp(radiusDp));
        if (stroke != 0) g.setStroke(dp(1), stroke);
        return g;
    }

    private TextView text(String s, float sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private TextView chip(String s, boolean selected) {
        TextView t = text(s, 13, selected ? 0xFF140F2E : TEXT, selected);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(14), dp(9), dp(14), dp(9));
        t.setBackground(round(selected ? ACCENT : CARD, selected ? 0 : 0x33FFFFFF, 18));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = dp(8);
        t.setLayoutParams(lp);
        return t;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Window w = getWindow();
        w.setStatusBarColor(BG);
        w.setNavigationBarColor(BG);

        scripts = Aksara.scripts();
        typefaces = new Typeface[scripts.length];
        for (int i = 0; i < scripts.length; i++) {
            try {
                typefaces[i] = Typeface.createFromAsset(getAssets(), scripts[i].fontAsset);
            } catch (Exception e) {
                typefaces[i] = Typeface.DEFAULT;
            }
        }

        final ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        sv.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(22), dp(16), dp(24));
        sv.addView(root);

        // header
        root.addView(text("Aksara Nusantara", 25, GOLD, true));
        root.addView(text("Latin \u21C4 Aksara Jawa, Bali, Sunda, Batak, Lontara \u2022 offline \u2022 tanpa iklan", 12, MUTED, false));

        // script chips
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout.LayoutParams hslp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hslp.topMargin = dp(14);
        scriptRow = new LinearLayout(this);
        scriptRow.setOrientation(LinearLayout.HORIZONTAL);
        hsv.addView(scriptRow);
        root.addView(hsv, hslp);

        // direction chips
        dirRow = new LinearLayout(this);
        dirRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams drlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        drlp.topMargin = dp(10);
        root.addView(dirRow, drlp);

        // input card
        LinearLayout inCard = new LinearLayout(this);
        inCard.setOrientation(LinearLayout.VERTICAL);
        inCard.setBackground(round(CARD, 0, 20));
        inCard.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams iclp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        iclp.topMargin = dp(14);
        root.addView(inCard, iclp);
        inCard.addView(text("MASUKKAN TEKS", 11, MUTED, true));
        input = new EditText(this);
        input.setBackground(null);
        input.setTextColor(TEXT);
        input.setTextSize(22);
        input.setHintTextColor(0xFF6E679A);
        input.setHint("Ketik di sini\u2026");
        input.setGravity(Gravity.TOP | Gravity.START);
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(2000)});
        input.setMinHeight(dp(96));
        input.setPadding(dp(2), dp(8), dp(2), dp(8));
        inCard.addView(input, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // output card
        LinearLayout outCard = new LinearLayout(this);
        outCard.setOrientation(LinearLayout.VERTICAL);
        outCard.setBackground(round(CARD, 0, 20));
        outCard.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams oclp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        oclp.topMargin = dp(12);
        root.addView(outCard, oclp);
        outCard.addView(text("HASIL", 11, MUTED, true));
        output = text("", 34, TEXT, false);
        output.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        output.setLineSpacing(dp(6), 1f);
        output.setTextIsSelectable(true);
        output.setMinHeight(dp(110));
        output.setPadding(dp(2), dp(10), dp(2), dp(10));
        outCard.addView(output, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // buttons row
        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams brlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        brlp.topMargin = dp(12);
        root.addView(btnRow, brlp);

        TextView bCopy = actionBtn("Salin");
        TextView bShare = actionBtn("Bagikan");
        TextView bSwap = actionBtn("Tukar");
        TextView bClear = actionBtn("Hapus");
        btnRow.addView(bCopy); btnRow.addView(bShare); btnRow.addView(bSwap); btnRow.addView(bClear);

        bCopy.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { copy(); }
        });
        bShare.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { share(); }
        });
        bSwap.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { swap(); }
        });
        bClear.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { input.setText(""); }
        });

        // example
        exampleBtn = text("", 13, ACCENT, true);
        exampleBtn.setPadding(dp(4), dp(12), dp(4), dp(4));
        root.addView(exampleBtn);
        exampleBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                String ex = scripts[scriptIdx].example;
                input.setText(latinToAksara ? ex : Aksara.fromLatin(ex, scripts[scriptIdx]));
            }
        });

        // note
        noteView = text("", 12, MUTED, false);
        noteView.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = dp(6);
        root.addView(noteView, nlp);

        // footer
        TextView disc = text("Transliterasi otomatis berbasis aturan Unicode, dibuat untuk belajar dan mengenal aksara daerah. Ejaan Sanskerta, kata serapan, atau ragam daerah tertentu bisa berbeda. Dibuat oleh APK Aja.", 11, 0xFF6E679A, false);
        disc.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(16);
        root.addView(disc, dlp);

        input.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            public void afterTextChanged(Editable s) {
                if (!updating) updateOutput();
            }
        });

        setContentView(sv);
        buildScriptChips();
        buildDirChips();
        applyScript(false);
        updateOutput();
    }

    private TextView actionBtn(String s) {
        TextView t = text(s, 13, TEXT, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, dp(11), 0, dp(11));
        t.setBackground(round(0xFF2A2560, 0, 14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.rightMargin = dp(6);
        lp.leftMargin = dp(2);
        t.setLayoutParams(lp);
        return t;
    }

    private void buildScriptChips() {
        scriptRow.removeAllViews();
        for (int i = 0; i < scripts.length; i++) {
            final int idx = i;
            TextView c = chip(scripts[i].label, i == scriptIdx);
            c.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (idx == scriptIdx) return;
                    scriptIdx = idx;
                    buildScriptChips();
                    applyScript(true);
                }
            });
            scriptRow.addView(c);
        }
    }

    private void buildDirChips() {
        dirRow.removeAllViews();
        TextView c1 = chip("Latin \u2192 Aksara", latinToAksara);
        TextView c2 = chip("Aksara \u2192 Latin", !latinToAksara);
        c1.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (latinToAksara) return;
                latinToAksara = true;
                buildDirChips();
                applyScript(false);
                updateOutput();
            }
        });
        c2.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (!latinToAksara) return;
                latinToAksara = false;
                buildDirChips();
                applyScript(false);
                updateOutput();
            }
        });
        dirRow.addView(c1);
        dirRow.addView(c2);
    }

    /** Refresh fonts, note and example label for the current script / direction. */
    private void applyScript(boolean resetInput) {
        Aksara.Script sc = scripts[scriptIdx];
        if (latinToAksara) {
            input.setTypeface(Typeface.DEFAULT);
            output.setTypeface(typefaces[scriptIdx]);
        } else {
            input.setTypeface(typefaces[scriptIdx]);
            output.setTypeface(Typeface.DEFAULT);
        }
        noteView.setText(sc.note);
        exampleBtn.setText("Coba contoh: \u201C" + sc.example + "\u201D");
        if (resetInput) {
            updating = true;
            input.setText(latinToAksara ? sc.example : Aksara.fromLatin(sc.example, sc));
            updating = false;
        }
        updateOutput();
    }

    private void updateOutput() {
        Aksara.Script sc = scripts[scriptIdx];
        String in = input.getText().toString();
        String out;
        if (in.trim().length() == 0) {
            out = "";
        } else if (latinToAksara) {
            out = Aksara.fromLatin(in, sc);
        } else {
            out = Aksara.toLatin(in, sc);
        }
        output.setText(out);
        output.setTextColor(out.length() == 0 ? MUTED : TEXT);
        if (out.length() == 0) {
            output.setText(latinToAksara ? "Hasil aksara akan muncul di sini." : "Hasil Latin akan muncul di sini.");
        }
    }

    private void copy() {
        String out = currentResult();
        if (out.length() == 0) {
            Toast.makeText(this, "Belum ada hasil untuk disalin", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("aksara", out));
        Toast.makeText(this, "Disalin ke papan klip", Toast.LENGTH_SHORT).show();
    }

    private void share() {
        String out = currentResult();
        if (out.length() == 0) {
            Toast.makeText(this, "Belum ada hasil untuk dibagikan", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, out);
        startActivity(Intent.createChooser(i, "Bagikan lewat"));
    }

    private void swap() {
        String out = currentResult();
        if (out.length() == 0) {
            Toast.makeText(this, "Belum ada hasil untuk ditukar", Toast.LENGTH_SHORT).show();
            return;
        }
        updating = true;
        input.setText(out);
        updating = false;
        latinToAksara = !latinToAksara;
        buildDirChips();
        applyScript(false);
        updateOutput();
    }

    private String currentResult() {
        if (input.getText().toString().trim().length() == 0) return "";
        Aksara.Script sc = scripts[scriptIdx];
        return latinToAksara ? Aksara.fromLatin(input.getText().toString(), sc) : Aksara.toLatin(input.getText().toString(), sc);
    }
}