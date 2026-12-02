package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.BaseFragment;

/** iOS-inspired DeGram onboarding. Authentication remains Telegram's native MTProto flow. */
public class DegramWelcomeActivity extends BaseFragment {

    private static final int WHITE = 0xFFF7F5FF;
    private static final int MUTED = 0xFFA8A5BA;
    private static final int PURPLE = 0xFF8957FF;

    @Override
    public View createView(Context context) {
        actionBar.setAddToContainer(false);

        FrameLayout root = new FrameLayout(context);
        GradientDrawable background = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF070812, 0xFF111126, 0xFF090A13});
        root.setBackground(background);

        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        FrameLayout.LayoutParams scrollLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        root.addView(scroll, scrollLp);

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        int side = AndroidUtilities.dp(24);
        content.setPadding(side, AndroidUtilities.dp(24), side, AndroidUtilities.dp(30));
        scroll.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ImageView spider = new ImageView(context);
        spider.setImageResource(R.drawable.ic_degram_spider);
        spider.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                AndroidUtilities.dp(132), AndroidUtilities.dp(132));
        iconLp.topMargin = AndroidUtilities.dp(18);
        content.addView(spider, iconLp);

        TextView title = label(context, "DeGram", 38, WHITE, true);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleLp = fullWidth();
        titleLp.topMargin = AndroidUtilities.dp(12);
        content.addView(title, titleLp);

        TextView subtitle = label(context, "Telegram, но с твоим характером", 15, MUTED, false);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subtitleLp = fullWidth();
        subtitleLp.topMargin = AndroidUtilities.dp(7);
        subtitleLp.bottomMargin = AndroidUtilities.dp(24);
        content.addView(subtitle, subtitleLp);

        LinearLayout features = new LinearLayout(context);
        features.setOrientation(LinearLayout.VERTICAL);
        features.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(8),
                AndroidUtilities.dp(16), AndroidUtilities.dp(8));
        features.setBackground(panel());
        addFeature(context, features, "До 50 аккаунтов", "Несколько профилей в одном приложении");
        addFeature(context, features, "DeGram Premium", "Дополнительные функции и возможности");
        addFeature(context, features, "Паутина и эффекты", "Собственный стиль интерфейса");
        addFeature(context, features, "Приватность", "Прозрачные настройки передачи данных");
        LinearLayout.LayoutParams featureLp = fullWidth();
        content.addView(features, featureLp);

        TextView login = button(context, "Войти", true);
        LinearLayout.LayoutParams loginLp = fullWidth();
        loginLp.topMargin = AndroidUtilities.dp(22);
        content.addView(login, loginLp);
        login.setOnClickListener(v -> openTelegramLogin());

        TextView register = button(context, "Создать аккаунт", false);
        LinearLayout.LayoutParams registerLp = fullWidth();
        registerLp.topMargin = AndroidUtilities.dp(10);
        content.addView(register, registerLp);
        register.setOnClickListener(v -> openTelegramLogin());

        TextView note = label(context,
                "Введите номер телефона. Если аккаунт ещё не создан, Telegram предложит зарегистрироваться после подтверждения номера.",
                12, MUTED, false);
        note.setGravity(Gravity.CENTER);
        note.setLineSpacing(AndroidUtilities.dp(3), 1f);
        LinearLayout.LayoutParams noteLp = fullWidth();
        noteLp.topMargin = AndroidUtilities.dp(14);
        content.addView(note, noteLp);

        fragmentView = root;
        return root;
    }

    private void openTelegramLogin() {
        presentFragment(new LoginActivity());
    }

    private void addFeature(Context context, LinearLayout parent, String title, String detail) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, AndroidUtilities.dp(11), 0, AndroidUtilities.dp(11));
        TextView heading = label(context, title, 16, WHITE, true);
        row.addView(heading, fullWidth());
        TextView description = label(context, detail, 13, MUTED, false);
        LinearLayout.LayoutParams detailLp = fullWidth();
        detailLp.topMargin = AndroidUtilities.dp(4);
        row.addView(description, detailLp);
        parent.addView(row, fullWidth());
        View divider = new View(context);
        divider.setBackgroundColor(0x333F3D58);
        parent.addView(divider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(1)));
    }

    private TextView button(Context context, String text, boolean primary) {
        TextView view = label(context, text, 16, WHITE, true);
        view.setGravity(Gravity.CENTER);
        view.setMinHeight(AndroidUtilities.dp(54));
        view.setBackground(buttonBackground(primary));
        view.setClickable(true);
        view.setFocusable(true);
        return view;
    }

    private GradientDrawable buttonBackground(boolean primary) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(primary ? PURPLE : 0xFF242333);
        drawable.setCornerRadius(AndroidUtilities.dp(17));
        if (!primary) {
            drawable.setStroke(AndroidUtilities.dp(1), 0xFF49445F);
        }
        return drawable;
    }

    private GradientDrawable panel() {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(0xCC1B1A2A);
        drawable.setCornerRadius(AndroidUtilities.dp(20));
        drawable.setStroke(AndroidUtilities.dp(1), 0x443F3D58);
        return drawable;
    }

    private TextView label(Context context, String text, int size, int color, boolean bold) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setIncludeFontPadding(false);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private LinearLayout.LayoutParams fullWidth() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }
}
