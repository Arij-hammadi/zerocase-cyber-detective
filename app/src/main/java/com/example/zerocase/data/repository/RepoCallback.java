package com.example.zerocase.data.repository;

/**
 * Result of an asynchronous repository operation.
 * Both methods are always called on the main (UI) thread.
 */
public interface RepoCallback<T> {
    void onSuccess(T data);
    void onError(String message);
}