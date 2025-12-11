package com.example.final_add_new_ticket;

import android.text.Editable;
import android.text.TextWatcher;

import java.util.function.Consumer;

public class SimpleTextWatcher implements TextWatcher {

    private Consumer<String> consumer;

    public SimpleTextWatcher(Consumer<String> consumer) {
        this.consumer = consumer;
    }

    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
    @Override public void afterTextChanged(Editable s) {
        consumer.accept(s.toString());
    }
}
