package com.example.netmirror4.ui.discover;

import android.content.Context;
import android.content.res.Resources;
import android.os.Parcelable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4StreamingService;
import com.example.netmirror4.ui.common.N4CollectionAdapter;
import com.example.netmirror4.ui.common.N4HorizontalSpaceDecoration;
import com.example.netmirror4.ui.common.N4Labels;
import com.example.netmirror4.ui.common.N4PosterAdapter;
import com.example.netmirror4.ui.common.N4PosterLookup;
import com.example.netmirror4.ui.common.N4ServiceBadges;

import java.util.HashMap;
import java.util.Map;

/**
 * Vertical list of Discover sections. Sections are diffed by key, so when one row's data
 * arrives only that row is re-bound. Rows with a horizontal list keep their scroll position
 * while they are recycled, so scrolling back up shows them where they were left.
 */
class N4DiscoverAdapter extends ListAdapter<N4DiscoverItem, RecyclerView.ViewHolder> {

    /** Placeholder cards per row while it loads: enough to fill a phone or tablet width. */
    private static final int N4_POSTER_PLACEHOLDERS = 5;
    private static final int N4_PERSON_PLACEHOLDERS = 6;

    private static final DiffUtil.ItemCallback<N4DiscoverItem> N4_DIFF =
            new DiffUtil.ItemCallback<N4DiscoverItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull N4DiscoverItem oldItem,
                                               @NonNull N4DiscoverItem newItem) {
                    return oldItem.getKey().equals(newItem.getKey());
                }

                @Override
                public boolean areContentsTheSame(@NonNull N4DiscoverItem oldItem,
                                                  @NonNull N4DiscoverItem newItem) {
                    return oldItem.hasSameContent(newItem);
                }
            };

    private final N4PosterLookup n4Lookup;
    private final N4DiscoverActions n4Actions;
    /** Poster rows share one pool so cards are reused across rows. */
    private final RecyclerView.RecycledViewPool n4PosterPool = new RecyclerView.RecycledViewPool();
    /** Horizontal scroll state per section key. */
    private final Map<String, Parcelable> n4RowStates = new HashMap<>();

    N4DiscoverAdapter(@NonNull N4PosterLookup lookup, @NonNull N4DiscoverActions actions) {
        super(N4_DIFF);
        this.n4Lookup = lookup;
        this.n4Actions = actions;
    }

    @Override
    public int getItemViewType(int position) {
        return getItem(position).getType();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case N4DiscoverItem.N4_TYPE_SERVICES_HEADER:
                return new N4ServicesHeaderHolder(
                        inflater.inflate(R.layout.n4_item_discover_services_header, parent, false),
                        n4Actions);
            case N4DiscoverItem.N4_TYPE_LINK:
                return new N4LinkHolder(
                        inflater.inflate(R.layout.n4_item_discover_link, parent, false), n4Actions);
            case N4DiscoverItem.N4_TYPE_PROMO:
                return new N4PromoHolder(
                        inflater.inflate(R.layout.n4_item_discover_promo_card, parent, false), n4Actions);
            case N4DiscoverItem.N4_TYPE_ERROR:
                return new N4ErrorHolder(inflater.inflate(R.layout.n4_item_status, parent, false),
                        n4Actions);
            case N4DiscoverItem.N4_TYPE_RAIL:
            case N4DiscoverItem.N4_TYPE_PEOPLE:
            case N4DiscoverItem.N4_TYPE_SHOWCASES:
            case N4DiscoverItem.N4_TYPE_COLLECTIONS:
            default:
                return new N4RowHolder(inflater.inflate(R.layout.n4_item_discover_row, parent, false),
                        viewType, n4PosterPool, n4Lookup, n4Actions);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        N4DiscoverItem item = getItem(position);
        switch (item.getType()) {
            case N4DiscoverItem.N4_TYPE_SERVICES_HEADER:
                ((N4ServicesHeaderHolder) holder).bind((N4DiscoverItem.N4ServicesHeader) item);
                break;
            case N4DiscoverItem.N4_TYPE_LINK:
                ((N4LinkHolder) holder).bind((N4DiscoverItem.N4Link) item);
                break;
            case N4DiscoverItem.N4_TYPE_PROMO:
                ((N4PromoHolder) holder).bind((N4DiscoverItem.N4Promo) item);
                break;
            case N4DiscoverItem.N4_TYPE_ERROR:
                // Static content, nothing to bind.
                break;
            default:
                N4RowHolder row = (N4RowHolder) holder;
                row.bind(item);
                row.restoreScroll(item.getKey(), n4RowStates.get(item.getKey()));
                break;
        }
    }

    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder holder) {
        if (holder instanceof N4RowHolder) {
            N4RowHolder row = (N4RowHolder) holder;
            if (row.n4BoundKey != null) {
                n4RowStates.put(row.n4BoundKey, row.saveScroll());
            }
        }
        super.onViewRecycled(holder);
    }

    // region View holders

    /** "Browse Your Services", flag and the service badges. */
    static final class N4ServicesHeaderHolder extends RecyclerView.ViewHolder {
        private final ImageView n4Flag;
        private final LinearLayout n4Chips;

        N4ServicesHeaderHolder(@NonNull View itemView, @NonNull N4DiscoverActions actions) {
            super(itemView);
            n4Flag = itemView.findViewById(R.id.n4_services_flag);
            n4Chips = itemView.findViewById(R.id.n4_services_chips);
            itemView.findViewById(R.id.n4_services_edit_row)
                    .setOnClickListener(v -> actions.onEditServices());
            n4Flag.setOnClickListener(v -> actions.onEditCountry());
            n4Chips.setOnClickListener(v -> actions.onEditServices());
        }

        void bind(@NonNull N4DiscoverItem.N4ServicesHeader item) {
            Context context = itemView.getContext();
            n4Flag.setImageResource(item.n4Country.getFlagRes());
            n4Flag.setContentDescription(
                    context.getString(R.string.n4_cd_selected_country,
                            N4Labels.of(context, item.n4Country.getName())));

            n4Chips.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(context);
            for (N4StreamingService service : item.n4Services) {
                TextView chip = (TextView) inflater.inflate(R.layout.n4_item_service_chip, n4Chips, false);
                N4ServiceBadges.apply(chip, service, R.drawable.n4_bg_logo_badge);
                chip.setContentDescription(service.getName());
                n4Chips.addView(chip);
            }
            n4Chips.setVisibility(item.n4Services.isEmpty() ? View.GONE : View.VISIBLE);
        }
    }

    static final class N4LinkHolder extends RecyclerView.ViewHolder {
        private final ImageView n4Icon;
        private final TextView n4Title;

        private final N4DiscoverActions n4Actions;

        N4LinkHolder(@NonNull View itemView, @NonNull N4DiscoverActions actions) {
            super(itemView);
            this.n4Actions = actions;
            n4Icon = itemView.findViewById(R.id.n4_link_icon);
            n4Title = itemView.findViewById(R.id.n4_link_title);
        }

        void bind(@NonNull N4DiscoverItem.N4Link item) {
            n4Icon.setImageResource(item.n4IconRes);
            n4Title.setText(item.n4TitleRes);
            itemView.setOnClickListener(v -> n4Actions.onLink(item.n4TitleRes));
        }
    }

    /** Error message with a Retry button. */
    static final class N4ErrorHolder extends RecyclerView.ViewHolder {
        N4ErrorHolder(@NonNull View itemView, @NonNull N4DiscoverActions actions) {
            super(itemView);
            itemView.findViewById(R.id.n4_status_progress).setVisibility(View.GONE);
            ((TextView) itemView.findViewById(R.id.n4_status_message)).setText(R.string.n4_error_load);
            itemView.findViewById(R.id.n4_status_retry).setOnClickListener(v -> actions.onRetry());
        }
    }

    static final class N4PromoHolder extends RecyclerView.ViewHolder {
        private final ImageView n4Icon;
        private final TextView n4Title;
        private final TextView n4Body;
        private final TextView n4Button;

        private final N4DiscoverActions n4Actions;

        N4PromoHolder(@NonNull View itemView, @NonNull N4DiscoverActions actions) {
            super(itemView);
            this.n4Actions = actions;
            n4Icon = itemView.findViewById(R.id.n4_promo_icon);
            n4Title = itemView.findViewById(R.id.n4_promo_title);
            n4Body = itemView.findViewById(R.id.n4_promo_body);
            n4Button = itemView.findViewById(R.id.n4_promo_button);
        }

        void bind(@NonNull N4DiscoverItem.N4Promo item) {
            n4Icon.setImageResource(item.n4IconRes);
            n4Title.setText(item.n4TitleRes);
            n4Body.setText(item.n4BodyRes);
            n4Button.setText(item.n4ButtonRes);
            n4Button.setOnClickListener(v -> n4Actions.onPromo(item.n4TitleRes, n4Button));
        }
    }

    /**
     * Title + horizontal list. The view type decides the list's layout manager, adapter and
     * spacing, so each holder only ever shows one kind of row.
     */
    static final class N4RowHolder extends RecyclerView.ViewHolder {
        private final TextView n4Title;
        private final TextView n4ViewAll;
        private final RecyclerView n4List;
        private final N4DiscoverActions n4Actions;

        @Nullable
        private N4PosterAdapter n4Posters;
        @Nullable
        private N4PersonAdapter n4People;
        @Nullable
        private N4ShowcaseAdapter n4Showcases;
        @Nullable
        private N4CollectionAdapter n4Collections;

        @Nullable
        String n4BoundKey;

        N4RowHolder(@NonNull View itemView, int viewType,
                  @NonNull RecyclerView.RecycledViewPool posterPool,
                  @NonNull N4PosterLookup lookup, @NonNull N4DiscoverActions actions) {
            super(itemView);
            this.n4Actions = actions;
            n4Title = itemView.findViewById(R.id.n4_discover_row_title);
            n4ViewAll = itemView.findViewById(R.id.n4_discover_row_view_all);
            n4List = itemView.findViewById(R.id.n4_discover_row_list);

            Context context = itemView.getContext();
            Resources res = context.getResources();
            int headerGap = res.getDimensionPixelSize(R.dimen.n4_discover_header_gap);
            int bottomPadding = res.getDimensionPixelSize(R.dimen.n4_discover_section_bottom);

            switch (viewType) {
                case N4DiscoverItem.N4_TYPE_PEOPLE:
                    // Two rows that scroll sideways; the cards carry their own gaps.
                    n4List.setLayoutManager(
                            new GridLayoutManager(context, 2, RecyclerView.HORIZONTAL, false));
                    n4People = new N4PersonAdapter(actions::onPerson);
                    n4List.setAdapter(n4People);
                    bottomPadding = 0;
                    break;
                case N4DiscoverItem.N4_TYPE_SHOWCASES:
                    n4List.setLayoutManager(horizontal(context));
                    n4List.addItemDecoration(new N4HorizontalSpaceDecoration(
                            res.getDimensionPixelSize(R.dimen.n4_showcase_gap)));
                    n4Showcases = new N4ShowcaseAdapter(lookup, actions::onService,
                            actions::onPosterClick);
                    n4List.setAdapter(n4Showcases);
                    bottomPadding = 0;
                    break;
                case N4DiscoverItem.N4_TYPE_COLLECTIONS:
                    n4List.setLayoutManager(horizontal(context));
                    n4List.addItemDecoration(new N4HorizontalSpaceDecoration(
                            res.getDimensionPixelSize(R.dimen.n4_collection_card_gap)));
                    n4Collections = new N4CollectionAdapter(actions::onCollection);
                    n4List.setAdapter(n4Collections);
                    headerGap = res.getDimensionPixelSize(R.dimen.n4_discover_collections_header_gap);
                    break;
                case N4DiscoverItem.N4_TYPE_RAIL:
                default:
                    LinearLayoutManager layoutManager = horizontal(context);
                    layoutManager.setRecycleChildrenOnDetach(true);
                    n4List.setLayoutManager(layoutManager);
                    n4List.setRecycledViewPool(posterPool);
                    n4List.addItemDecoration(new N4HorizontalSpaceDecoration(
                            res.getDimensionPixelSize(R.dimen.n4_poster_card_gap)));
                    n4Posters = new N4PosterAdapter(lookup, actions);
                    n4List.setAdapter(n4Posters);
                    break;
            }

            ViewGroup.MarginLayoutParams params =
                    (ViewGroup.MarginLayoutParams) n4List.getLayoutParams();
            params.topMargin = headerGap;
            n4List.setLayoutParams(params);
            itemView.setPadding(itemView.getPaddingLeft(), itemView.getPaddingTop(),
                    itemView.getPaddingRight(), bottomPadding);
        }

        private static LinearLayoutManager horizontal(Context context) {
            return new LinearLayoutManager(context, RecyclerView.HORIZONTAL, false);
        }

        void bind(@NonNull N4DiscoverItem item) {
            if (item instanceof N4DiscoverItem.N4Rail && n4Posters != null) {
                N4DiscoverItem.N4Rail rail = (N4DiscoverItem.N4Rail) item;
                bindHeader(rail.getTitleRes(), true);
                n4ViewAll.setOnClickListener(v -> n4Actions.onViewAll(rail.n4Rail));
                if (rail.n4Loading) {
                    n4Posters.showPlaceholders(N4_POSTER_PLACEHOLDERS);
                } else {
                    n4Posters.submit(rail.n4Items);
                }
            } else if (item instanceof N4DiscoverItem.N4People && n4People != null) {
                N4DiscoverItem.N4People row = (N4DiscoverItem.N4People) item;
                bindHeader(row.n4TitleRes, false);
                if (row.n4Loading) {
                    n4People.showPlaceholders(N4_PERSON_PLACEHOLDERS);
                } else {
                    n4People.submit(row.n4People);
                }
            } else if (item instanceof N4DiscoverItem.N4Showcases && n4Showcases != null) {
                N4DiscoverItem.N4Showcases row = (N4DiscoverItem.N4Showcases) item;
                bindHeader(row.n4TitleRes, false);
                n4Showcases.submit(row.n4Showcases);
            } else if (item instanceof N4DiscoverItem.N4FeaturedCollections && n4Collections != null) {
                N4DiscoverItem.N4FeaturedCollections row = (N4DiscoverItem.N4FeaturedCollections) item;
                bindHeader(row.n4TitleRes, false);
                n4Collections.submit(row.n4Collections);
            }
        }

        private void bindHeader(@StringRes int titleRes, boolean showViewAll) {
            n4Title.setText(titleRes);
            n4ViewAll.setVisibility(showViewAll ? View.VISIBLE : View.GONE);
        }

        @Nullable
        Parcelable saveScroll() {
            RecyclerView.LayoutManager layoutManager = n4List.getLayoutManager();
            return layoutManager == null ? null : layoutManager.onSaveInstanceState();
        }

        /** Call after {@link #bind}: puts the row back where it was, or at the start. */
        void restoreScroll(@NonNull String key, @Nullable Parcelable state) {
            n4BoundKey = key;
            RecyclerView.LayoutManager layoutManager = n4List.getLayoutManager();
            if (layoutManager == null) {
                return;
            }
            if (state != null) {
                layoutManager.onRestoreInstanceState(state);
            } else {
                n4List.scrollToPosition(0);
            }
        }
    }

    // endregion
}
