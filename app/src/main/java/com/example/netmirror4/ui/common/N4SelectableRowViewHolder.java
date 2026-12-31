package com.example.netmirror4.ui.common;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StyleRes;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror4.R;

/**
 * ViewHolder for {@code item_selectable_row}, shared by the country and service lists.
 * Adapters fill the logo slot with either a flag or a text badge, then set the selection.
 */
public class N4SelectableRowViewHolder extends RecyclerView.ViewHolder {

    private final ImageView n4Flag;
    private final TextView n4Badge;
    private final TextView n4Title;
    private final TextView n4Subtitle;

    public N4SelectableRowViewHolder(@NonNull View itemView) {
        super(itemView);
        n4Flag = itemView.findViewById(R.id.n4_row_flag);
        n4Badge = itemView.findViewById(R.id.n4_row_badge);
        n4Title = itemView.findViewById(R.id.n4_row_title);
        n4Subtitle = itemView.findViewById(R.id.n4_row_subtitle);

        // Round the flag corners using the badge shape as outline.
        n4Flag.setBackgroundResource(R.drawable.n4_bg_logo_badge);
        n4Flag.setClipToOutline(true);
    }

    @NonNull
    public static N4SelectableRowViewHolder create(@NonNull ViewGroup parent) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.n4_item_selectable_row, parent, false);
        return new N4SelectableRowViewHolder(view);
    }

    public void bindText(@NonNull String titleText, @Nullable String subtitleText,
                         @StyleRes int titleAppearance) {
        n4Title.setText(titleText);
        n4Title.setTextAppearance(titleAppearance);
        n4Subtitle.setText(subtitleText);
        n4Subtitle.setVisibility(subtitleText == null ? View.GONE : View.VISIBLE);
    }

    public void showFlag(@DrawableRes int flagRes) {
        n4Badge.setVisibility(View.GONE);
        n4Flag.setVisibility(View.VISIBLE);
        n4Flag.setImageResource(flagRes);
    }

    /** Placeholder logo: rounded box tinted with the brand colour, or the gradient "FREE" box. */
    public void showBadge(@NonNull String label, @ColorInt int background, @ColorInt int textColor,
                          boolean gradient) {
        n4Flag.setVisibility(View.GONE);
        n4Badge.setVisibility(View.VISIBLE);
        N4ServiceBadges.apply(n4Badge, label, background, textColor, gradient, R.drawable.n4_bg_logo_badge);
    }

    /** Selected state drives the magenta border + radio button via drawable selectors. */
    public void setChecked(boolean checked) {
        itemView.setSelected(checked);
        itemView.setContentDescription(n4Title.getText() + ", " + itemView.getContext().getString(
                checked ? R.string.n4_cd_selected : R.string.n4_cd_not_selected));
    }
}
