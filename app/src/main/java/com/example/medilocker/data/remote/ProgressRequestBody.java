package com.example.medilocker.data.remote;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import okio.Buffer;
import okio.BufferedSink;
import okio.ForwardingSink;
import okio.Okio;
import okio.Sink;

public class ProgressRequestBody extends RequestBody {

    public interface UploadCallback {
        void onProgressUpdate(int percentage);
    }

    private final RequestBody requestBody;
    private final UploadCallback callback;

    public ProgressRequestBody(RequestBody requestBody, UploadCallback callback) {
        this.requestBody = requestBody;
        this.callback = callback;
    }

    @Override
    public MediaType contentType() {
        return requestBody.contentType();
    }

    @Override
    public long contentLength() throws IOException {
        return requestBody.contentLength();
    }

    @Override
    public void writeTo(@NonNull BufferedSink sink) throws IOException {
        long contentLength = contentLength();
        if (contentLength == -1) {
            requestBody.writeTo(sink);
            return;
        }

        BufferedSink countingSink = Okio.buffer(new CountingSink(sink, contentLength, callback));
        requestBody.writeTo(countingSink);
        countingSink.flush();
    }

    private static class CountingSink extends ForwardingSink {
        private final long totalBytes;
        private final UploadCallback callback;
        private long bytesWritten = 0;

        public CountingSink(Sink delegate, long totalBytes, UploadCallback callback) {
            super(delegate);
            this.totalBytes = totalBytes;
            this.callback = callback;
        }

        @Override
        public void write(@NonNull Buffer source, long byteCount) throws IOException {
            super.write(source, byteCount);
            bytesWritten += byteCount;
            int percentage = (int) (100 * bytesWritten / totalBytes);
            if (callback != null) {
                callback.onProgressUpdate(percentage);
            }
        }
    }
}
