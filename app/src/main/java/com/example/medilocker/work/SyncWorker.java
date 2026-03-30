package com.example.medilocker.work;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.medilocker.data.Repository;
import com.example.medilocker.data.remote.NetworkUtils;

/**
 * SyncWorker: when online, pulls latest data from backend → Room and (optionally) pushes pending.
 */
public class SyncWorker extends Worker {

    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            if (!NetworkUtils.isNetworkAvailable(getApplicationContext())) {
                return Result.retry();
            }
            Repository repo = new Repository(getApplicationContext());
            boolean ok = repo.syncAllFromRemote();
            if (!ok) return Result.retry();
            repo.pushPendingToRemote();
            return Result.success();
        } catch (Exception e) {
            return Result.retry();
        }
    }
}