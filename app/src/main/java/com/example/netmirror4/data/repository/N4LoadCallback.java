package com.example.netmirror4.data.repository;

import androidx.annotation.NonNull;

/** Result of a background load. Both methods are called on the main thread. */
public interface N4LoadCallback<T> {

    void onLoaded(@NonNull T result);

    void onFailed(@NonNull Exception error);
}
