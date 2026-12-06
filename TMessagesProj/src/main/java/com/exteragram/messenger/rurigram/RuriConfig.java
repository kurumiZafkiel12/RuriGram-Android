package com.exteragram.messenger.rurigram;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import org.telegram.messenger.ApplicationLoader;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public final class RuriConfig {
    private static final String PREFS_NAME = "rurigram_config";
    private static final String KEY_GHOST_ENABLED = "ghost_enabled";
    private static final String KEY_GHOST_NO_READ = "ghost_no_read";
    private static final String KEY_GHOST_NO_TYPING = "ghost_no_typing";
    private static final String KEY_GHOST_OFFLINE = "ghost_offline";
    private static final String KEY_ANTI_DELETE = "anti_delete";
    private static final String KEY_DELETED_IDS = "deleted_msg_ids";
    private static final String KEY_REGEX_ENABLED = "regex_filter_enabled";
    private static final String KEY_REGEX_PATTERNS = "regex_filter_patterns";
    private static final String KEY_LIQUID_GLASS = "liquid_glass_enabled";
    private static final String KEY_GLASS_BUBBLES = "liquid_glass_bubbles";

    private static volatile boolean loaded = false;
    private static SharedPreferences prefs;

    public static volatile boolean ghostModeEnabled = false;
    public static volatile boolean ghostDontSendRead = true;
    public static volatile boolean ghostDontSendTyping = true;
    public static volatile boolean ghostAlwaysOffline = true;

    public static volatile boolean antiDeleteEnabled = true;

    public static volatile boolean regexFilterEnabled = false;
    public static volatile String regexFilterPatterns = "";
    private static volatile List<Pattern> compiledPatterns = Collections.emptyList();

    public static volatile boolean liquidGlassEnabled = true;
    public static volatile boolean liquidGlassBubbles = true;

    private static final Set<String> deletedKeys = Collections.synchronizedSet(new HashSet<>());

    public static void ensureLoaded() {
        if (loaded) {
            return;
        }
        synchronized (RuriConfig.class) {
            if (loaded) {
                return;
            }
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx == null) {
                return;
            }
            prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            ghostModeEnabled = prefs.getBoolean(KEY_GHOST_ENABLED, false);
            ghostDontSendRead = prefs.getBoolean(KEY_GHOST_NO_READ, true);
            ghostDontSendTyping = prefs.getBoolean(KEY_GHOST_NO_TYPING, true);
            ghostAlwaysOffline = prefs.getBoolean(KEY_GHOST_OFFLINE, true);
            antiDeleteEnabled = prefs.getBoolean(KEY_ANTI_DELETE, true);
            regexFilterEnabled = prefs.getBoolean(KEY_REGEX_ENABLED, false);
            regexFilterPatterns = prefs.getString(KEY_REGEX_PATTERNS, "");
            liquidGlassEnabled = prefs.getBoolean(KEY_LIQUID_GLASS, true);
            liquidGlassBubbles = prefs.getBoolean(KEY_GLASS_BUBBLES, true);

            Set<String> saved = prefs.getStringSet(KEY_DELETED_IDS, null);
            if (saved != null) {
                deletedKeys.addAll(saved);
            }
            recompilePatterns();
            loaded = true;
        }
    }

    private static void saveBool(String key, boolean value) {
        ensureLoaded();
        if (prefs != null) {
            prefs.edit().putBoolean(key, value).apply();
        }
    }

    public static void setGhostModeEnabled(boolean value) {
        ghostModeEnabled = value;
        saveBool(KEY_GHOST_ENABLED, value);
    }

    public static void setGhostDontSendRead(boolean value) {
        ghostDontSendRead = value;
        saveBool(KEY_GHOST_NO_READ, value);
    }

    public static void setGhostDontSendTyping(boolean value) {
        ghostDontSendTyping = value;
        saveBool(KEY_GHOST_NO_TYPING, value);
    }

    public static void setGhostAlwaysOffline(boolean value) {
        ghostAlwaysOffline = value;
        saveBool(KEY_GHOST_OFFLINE, value);
    }

    public static void setAntiDeleteEnabled(boolean value) {
        antiDeleteEnabled = value;
        saveBool(KEY_ANTI_DELETE, value);
    }

    public static void setRegexFilterEnabled(boolean value) {
        regexFilterEnabled = value;
        saveBool(KEY_REGEX_ENABLED, value);
    }

    public static void setRegexFilterPatterns(String patterns) {
        ensureLoaded();
        regexFilterPatterns = patterns == null ? "" : patterns;
        recompilePatterns();
        if (prefs != null) {
            prefs.edit().putString(KEY_REGEX_PATTERNS, regexFilterPatterns).apply();
        }
    }

    public static void setLiquidGlassEnabled(boolean value) {
        liquidGlassEnabled = value;
        saveBool(KEY_LIQUID_GLASS, value);
    }

    public static void setLiquidGlassBubbles(boolean value) {
        liquidGlassBubbles = value;
        saveBool(KEY_GLASS_BUBBLES, value);
    }

    private static void recompilePatterns() {
        if (TextUtils.isEmpty(regexFilterPatterns)) {
            compiledPatterns = Collections.emptyList();
            return;
        }
        String[] lines = regexFilterPatterns.split("\\r?\\n");
        List<Pattern> list = new ArrayList<>();
        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty()) {
                continue;
            }
            try {
                list.add(Pattern.compile(line, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE));
            } catch (Exception ignored) {
                list.add(Pattern.compile(Pattern.quote(line), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE));
            }
        }
        compiledPatterns = list;
    }

    public static boolean matchesFilter(CharSequence text) {
        ensureLoaded();
        if (!regexFilterEnabled || TextUtils.isEmpty(text)) {
            return false;
        }
        List<Pattern> list = compiledPatterns;
        if (list.isEmpty()) {
            return false;
        }
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).matcher(text).find()) {
                return true;
            }
        }
        return false;
    }

    public static void markDeleted(long dialogId, List<Integer> messageIds) {
        ensureLoaded();
        if (messageIds == null || messageIds.isEmpty()) {
            return;
        }
        synchronized (deletedKeys) {
            for (int i = 0; i < messageIds.size(); i++) {
                Integer id = messageIds.get(i);
                if (id != null) {
                    deletedKeys.add(dialogId + ":" + id);
                }
            }
            if (deletedKeys.size() > 5000) {
                // Keep memory & prefs bounded.
                int toDrop = deletedKeys.size() - 4000;
                var it = deletedKeys.iterator();
                while (it.hasNext() && toDrop-- > 0) {
                    it.next();
                    it.remove();
                }
            }
            if (prefs != null) {
                prefs.edit().putStringSet(KEY_DELETED_IDS, new HashSet<>(deletedKeys)).apply();
            }
        }
    }

    public static boolean isDeleted(long dialogId, int messageId) {
        ensureLoaded();
        if (!antiDeleteEnabled) {
            return false;
        }
        return deletedKeys.contains(dialogId + ":" + messageId)
            || deletedKeys.contains("0:" + messageId);
    }
}
