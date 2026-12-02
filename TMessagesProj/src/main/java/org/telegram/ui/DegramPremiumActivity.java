package org.telegram.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.messenger.DegramApi;
import org.telegram.messenger.DegramPremium;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;

/** DeGram personal premium: iOS-inspired grouped plan and purchase screen. */
public class DegramPremiumActivity extends BaseFragment {

    private static final int TEXT = 0xFF1C1C1E;
    private static final int SECONDARY = 0xFF8E8E93;
    private static final int BLUE = 0xFF007AFF;
    private static final int GREEN = 0xFF34C759;
    private static final int CARD = 0xFFFFFFFF;

    private LinearLayout list;
    private String pendingCode;
    private boolean polling;
    private int pollCount;

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setTitle("DeGram Premium");
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) finishFragment();
            }
        });

        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        scroll.setPadding(0, AndroidUtilities.dp(8), 0, AndroidUtilities.dp(28));

        list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        int side = AndroidUtilities.dp(16);
        list.setPadding(side, 0, side, 0);
        scroll.addView(list, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        fragmentView = scroll;

        build(context);
        DegramApi.refresh(() -> {
            Context ctx = getParentActivity();
            if (ctx != null && list != null) build(ctx);
        });
        return fragmentView;
    }

    @Override
    public void onFragmentDestroy() {
        polling = false;
        list = null;
        super.onFragmentDestroy();
    }

    private void build(Context context) {
        if (list == null) return;
        list.removeAllViews();

        addHero(context);
        addSectionTitle(context, "ПОДПИСКА");
        addStatusCard(context);

        addSectionTitle(context, "ВЫБЕРИТЕ ПЛАН");
        JSONArray plans = DegramApi.getPlans();
        if (plans == null || plans.length() == 0) {
            LinearLayout empty = card(context);
            addLabel(context, empty, "Тарифы пока не загружены", 16, TEXT, true);
            addLabel(context, empty, "Проверьте подключение к интернету и попробуйте ещё раз.", 14, SECONDARY, false);
            list.addView(empty, cardParams());
            return;
        }

        for (int i = 0; i < plans.length(); i++) {
            JSONObject plan = plans.optJSONObject(i);
            if (plan == null) continue;
            final String id = plan.optString("id");
            LinearLayout planCard = card(context);
            addLabel(context, planCard, plan.optString("title", "DeGram Premium"), 19, TEXT, true);
            addLabel(context, planCard, "Все возможности DeGram и до 50 аккаунтов", 14, SECONDARY, false);

            LinearLayout actions = new LinearLayout(context);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setGravity(Gravity.CENTER_VERTICAL);
            actions.addView(makeButton(context, "  " + plan.optInt("stars") + " Stars", () -> buy(id, "stars"), true), buttonParams(true));
            actions.addView(makeButton(context, trimTon(plan.optDouble("ton")) + " TON", () -> buy(id, "gram"), false), buttonParams(false));
            LinearLayout.LayoutParams actionLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            actionLp.topMargin = AndroidUtilities.dp(14);
            planCard.addView(actions, actionLp);
            list.addView(planCard, cardParams());
        }

        addSectionTitle(context, "ВОЗМОЖНОСТИ");
        LinearLayout features = card(context);
        addFeature(context, features, "person.2", "До 50 аккаунтов", "Управляйте всеми своими профилями");
        addDivider(context, features);
        addFeature(context, features, "sparkles", "Функции DeGram", "Дополнительные возможности клиента");
        addDivider(context, features);
        addFeature(context, features, "lock.shield", "Личный Premium", "Не зависит от подписки Telegram");
        list.addView(features, cardParams());

        TextView footnote = new TextView(context);
        footnote.setText("Платёж обрабатывается выбранным способом. Статус подписки обновится после подтверждения оплаты.");
        footnote.setTextColor(SECONDARY);
        footnote.setTextSize(12);
        footnote.setGravity(Gravity.CENTER);
        footnote.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(8), AndroidUtilities.dp(12), 0);
        list.addView(footnote, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void addHero(Context context) {
        TextView eyebrow = new TextView(context);
        eyebrow.setText("DEGRAM");
        eyebrow.setTextColor(BLUE);
        eyebrow.setTextSize(12);
        eyebrow.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        eyebrow.setLetterSpacing(0.12f);
        eyebrow.setGravity(Gravity.CENTER);
        list.addView(eyebrow, fullWidth());
        TextView title = new TextView(context);
        title.setText("Больше свободы.\nБольше возможностей.");
        title.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        title.setTextSize(27);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setLineSpacing(AndroidUtilities.dp(2), 1f);
        LinearLayout.LayoutParams titleLp = fullWidth();
        titleLp.topMargin = AndroidUtilities.dp(8);
        titleLp.bottomMargin = AndroidUtilities.dp(10);
        list.addView(title, titleLp);
        TextView subtitle = new TextView(context);
        subtitle.setText("Ваш мессенджер — ваши правила.");
        subtitle.setTextColor(SECONDARY);
        subtitle.setTextSize(15);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subLp = fullWidth();
        subLp.bottomMargin = AndroidUtilities.dp(12);
        list.addView(subtitle, subLp);
    }

    private void addSectionTitle(Context context, String value) {
        TextView title = new TextView(context);
        title.setText(value);
        title.setTextColor(SECONDARY);
        title.setTextSize(11);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setLetterSpacing(0.08f);
        title.setPadding(AndroidUtilities.dp(4), AndroidUtilities.dp(18), AndroidUtilities.dp(4), AndroidUtilities.dp(8));
        list.addView(title, fullWidth());
    }

    private void addStatusCard(Context context) {
        LinearLayout box = card(context);
        boolean active = DegramPremium.isActive();
        addLabel(context, box, active ? "Premium активен" : "Бесплатный план", 17, TEXT, true);
        addLabel(context, box, active
                ? "Вам доступно до " + DegramPremium.LIMIT_PREMIUM + " аккаунтов."
                : "Сейчас доступно " + DegramPremium.LIMIT_FREE + " аккаунтов. С Premium — до " + DegramPremium.LIMIT_PREMIUM + ".",
                14, SECONDARY, false);
        list.addView(box, cardParams());
    }

    private void addFeature(Context context, LinearLayout parent, String symbol, String title, String detail) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(AndroidUtilities.dp(2), AndroidUtilities.dp(5), AndroidUtilities.dp(2), AndroidUtilities.dp(5));
        addLabel(context, row, title, 15, TEXT, true);
        addLabel(context, row, detail, 13, SECONDARY, false);
        parent.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void addDivider(Context context, LinearLayout parent) {
        View line = new View(context);
        line.setBackgroundColor(0xFFE5E5EA);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(0.7f));
        parent.addView(line, lp);
    }

    private LinearLayout card(Context context) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(15),
                AndroidUtilities.dp(16), AndroidUtilities.dp(16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(CARD);
        bg.setCornerRadius(AndroidUtilities.dp(16));
        box.setBackground(bg);
        return box;
    }

    private void addLabel(Context context, LinearLayout parent, String value, int size, int color, boolean bold) {
        TextView tv = new TextView(context);
        tv.setText(value);
        tv.setTextSize(size);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        tv.setGravity(Gravity.START);
        tv.setIncludeFontPadding(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (parent.getChildCount() > 0) lp.topMargin = AndroidUtilities.dp(6);
        parent.addView(tv, lp);
    }

    private TextView makeButton(Context context, String text, Runnable onClick, boolean primary) {
        TextView button = new TextView(context);
        button.setText(text);
        button.setTextSize(14);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setTextColor(primary ? Color.WHITE : BLUE);
        button.setMinHeight(AndroidUtilities.dp(46));
        button.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(10), AndroidUtilities.dp(8), AndroidUtilities.dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(primary ? BLUE : 0xFFEAF2FF);
        bg.setCornerRadius(AndroidUtilities.dp(12));
        button.setBackground(bg);
        button.setOnClickListener(v -> onClick.run());
        return button;
    }

    private LinearLayout.LayoutParams buttonParams(boolean first) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (first) lp.rightMargin = AndroidUtilities.dp(6);
        else lp.leftMargin = AndroidUtilities.dp(6);
        return lp;
    }

    private LinearLayout.LayoutParams cardParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = AndroidUtilities.dp(8);
        return lp;
    }

    private LinearLayout.LayoutParams fullWidth() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private String trimTon(double amount) {
        if (amount == (long) amount) return String.valueOf((long) amount);
        return String.valueOf(amount);
    }

    private void buy(String planId, String method) {
        long userId = UserConfig.getInstance(currentAccount).getClientUserId();
        DegramApi.createPayment(userId, planId, method, (json, err) -> {
            Context ctx = getParentActivity();
            if (ctx == null) return;
            if (json == null) {
                toast(ctx, "Ошибка: " + err);
                return;
            }
            pendingCode = json.optString("code");
            String url = json.optString("url");
            if ("stars".equals(method)) {
                Browser.openUrl(ctx, url);
            } else {
                AndroidUtilities.addToClipboard(json.optString("comment"));
                toast(ctx, "Переведите " + json.optDouble("amount") + " TON на "
                        + json.optString("wallet") + " с комментарием "
                        + json.optString("comment") + " (комментарий скопирован)");
                try {
                    ctx.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                } catch (Exception ignore) {
                }
            }
            polling = true;
            pollCount = 0;
            AndroidUtilities.runOnUIThread(this::poll, 4000);
        });
    }

    private void poll() {
        if (!polling || pendingCode == null || ++pollCount > 150) {
            polling = false;
            return;
        }
        DegramApi.payStatus(pendingCode, (json, err) -> {
            if (!polling) return;
            String status = json == null ? "" : json.optString("status");
            if ("paid".equals(status)) {
                polling = false;
                DegramApi.refresh(() -> {
                    Context ctx = getParentActivity();
                    if (ctx != null && list != null) {
                        toast(ctx, "Premium активирован");
                        build(ctx);
                    }
                });
            } else if ("rejected".equals(status) || "expired".equals(status)) {
                polling = false;
            } else {
                AndroidUtilities.runOnUIThread(this::poll, 4000);
            }
        });
    }

    private void toast(Context ctx, String text) {
        Toast.makeText(ctx, text, Toast.LENGTH_LONG).show();
    }
}
