package http.server;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public final class ResizableByteBuffer {

    private byte[] buffer;
    private int position;

    private static final int DEFAULT_CAPACITY = 256;

    public ResizableByteBuffer() {
        this(DEFAULT_CAPACITY);
    }

    public ResizableByteBuffer(int initialCapacity) {
        if (initialCapacity <= 0) {
            throw new IllegalArgumentException("Initial capacity must be > 0");
        }
        this.buffer = new byte[initialCapacity];
        this.position = 0;
    }

    public void push(byte b) {
        ensureCapacity(position + 1);
        buffer[position++] = b;
    }

    public void push(byte[] src) {
        push(src, 0, src.length);
    }

    public void push(byte[] src, int offset, int length) {
        if (src == null) {
            throw new IllegalArgumentException("Source array is null");
        }
        if (offset < 0 || length < 0 || offset + length > src.length) {
            throw new IndexOutOfBoundsException();
        }

        ensureCapacity(position + length);
        System.arraycopy(src, offset, buffer, position, length);
        position += length;
    }

    public byte[] readBytes(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n must be >= 0");
        }
        if (n > position) {
            return null;
        }

        byte[] result = Arrays.copyOfRange(buffer, 0, n);

        int remaining = position - n;
        if (remaining > 0) {
            System.arraycopy(buffer, n, buffer, 0, remaining);
        }

        position = remaining;
        return result;
    }


    public String readLine() {
        for (int i = 0; i < position - 1; i++) {
            if (buffer[i] == '\r' && buffer[i + 1] == '\n') {

                String line = new String(buffer, 0, i, StandardCharsets.US_ASCII);

                int bytesToRemove = i + 2;
                int remaining = position - bytesToRemove;

                if (remaining > 0) {
                    System.arraycopy(buffer, bytesToRemove, buffer, 0, remaining);
                }

                position = remaining;
                return line;
            }
        }

        return null;
    }


    public int size() {
        return position;
    }

    public boolean isEmpty() {
        return position == 0;
    }

    public void clear() {
        position = 0;
    }

    private void ensureCapacity(int minCapacity) {
        if (minCapacity <= buffer.length) {
            return;
        }

        int newCapacity = buffer.length;
        while (newCapacity < minCapacity) {
            newCapacity *= 2;
        }

        buffer = Arrays.copyOf(buffer, newCapacity);
    }
}

