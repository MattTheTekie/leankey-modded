package com.liskovsoft.leankeyboard.ime;

import android.inputmethodservice.InputMethodService;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Log;
import android.view.inputmethod.CompletionInfo;
import android.view.inputmethod.EditorInfo;
import java.util.ArrayList;
import java.util.List;

public class LeanbackSuggestionsFactory {
    private static final String TAG = "LbSuggestionsFactory";
    private static final boolean DEBUG = Log.isLoggable(TAG, Log.DEBUG);
    private static final int MODE_AUTO_COMPLETE = 2;
    private static final int MODE_DEFAULT = 0;
    private static final int MODE_DOMAIN = 1;
    private final InputMethodService mContext;
    private final int mNumSuggestions;
    private final ArrayList<String> mSuggestions = new ArrayList<>();
    private final FutoDictionary mFutoDictionary;
    private int mMode;
    private CompletionInfo[] mCompletions;
    private String mCurrentWord = "";

    public LeanbackSuggestionsFactory(InputMethodService context, int numSuggestions, Runnable onDictionaryLoaded) {
        mContext = context;
        mNumSuggestions = numSuggestions;
        mFutoDictionary = new FutoDictionary(context, onDictionaryLoaded);
        clearSuggestions();
    }

    public void clearSuggestions() {
        mSuggestions.clear();
        mSuggestions.add(null);
    }

    public String getCurrentWord() {
        return mCurrentWord;
    }

    public String getAutoCorrection() {
        return mFutoDictionary.correction(mCurrentWord);
    }

    public void createSuggestions() {
        clearSuggestions();
        if (mMode == MODE_DOMAIN) {
            String[] domains = mContext.getResources().getStringArray(com.liskovsoft.leankeykeyboard.R.array.common_domains);
            for (String domain : domains) mSuggestions.add(domain);
        }
    }

    public ArrayList<String> getSuggestions() {
        return mSuggestions;
    }

    public CompletionInfo findCompletion(CharSequence text) {
        if (mCompletions == null || text == null) return null;
        for (CompletionInfo info : mCompletions) {
            if (info != null && info.getText() != null && text.toString().contentEquals(info.getText())) {
                return info;
            }
        }
        return null;
    }

    public void onDisplayCompletions(CompletionInfo[] infos) {
        mCompletions = infos;
        createSuggestions();
        int len = infos == null ? 0 : infos.length;
        for (int i = 0; i < len && mSuggestions.size() < mNumSuggestions
                && !TextUtils.isEmpty(infos[i].getText()); ++i) {
            mSuggestions.add(i, infos[i].getText().toString());
        }
        if (DEBUG) {
            for (int i = 0; i < mSuggestions.size(); ++i) Log.d(TAG, "completion " + i + ": " + mSuggestions.get(i));
        }
    }

    /** Updates the suggestion row from the text immediately before the cursor. */
    public void updateTypedWord(CharSequence beforeCursor) {
        mCurrentWord = "";
        if (mMode != MODE_DEFAULT || mCompletions != null) return;
        clearSuggestions();
        if (TextUtils.isEmpty(beforeCursor)) return;
        String text = beforeCursor.toString();
        int start = text.length();
        while (start > 0) {
            char c = text.charAt(start - 1);
            if (!Character.isLetter(c) && c != '\'') break;
            start--;
        }
        if (start == text.length()) return;
        String word = text.substring(start);
        mCurrentWord = word;
        if (word.length() < 2) return;
        List<String> suggestions = mFutoDictionary.suggest(word, mNumSuggestions - 1);
        mSuggestions.addAll(suggestions);
    }

    public void onStartInput(EditorInfo info) {
        mCompletions = null;
        mCurrentWord = "";
        clearSuggestions();
        mMode = MODE_DEFAULT;
        if ((info.inputType & InputType.TYPE_TEXT_FLAG_AUTO_COMPLETE) != 0) {
            mMode = MODE_AUTO_COMPLETE;
        }
        switch (LeanbackUtils.getInputTypeClass(info)) {
            case InputType.TYPE_CLASS_TEXT:
                switch (LeanbackUtils.getInputTypeVariation(info)) {
                    case InputType.TYPE_DATETIME_VARIATION_TIME:
                    case InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS:
                        mMode = MODE_DOMAIN;
                        return;
                    default:
                        return;
                }
            default:
        }
    }

    public boolean shouldSuggestionsAmend() {
        return mMode == MODE_DOMAIN;
    }
}
