package com.example.netmirror4.data.remote.dto;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

/** One page of a TMDB list response (trending, discover, popular people, ...). */
public final class N4TmdbPage<T> {

    @SerializedName("page")
    private int n4Page;

    @SerializedName("total_pages")
    private int n4TotalPages;

    @SerializedName("results")
    private List<T> n4Results;

    public int getPage() {
        return n4Page;
    }

    public int getTotalPages() {
        return n4TotalPages;
    }

    @NonNull
    public List<T> getResults() {
        return n4Results != null ? n4Results : Collections.emptyList();
    }
}
