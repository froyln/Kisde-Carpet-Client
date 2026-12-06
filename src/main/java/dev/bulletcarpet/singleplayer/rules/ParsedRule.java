package dev.bulletcarpet.singleplayer.rules;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class ParsedRule {
    public final Field field;
    public final String name;
    public final String desc;
    public final List<String> extra;
    public final List<RuleCategory> categories;
    public final List<String> options;
    public final boolean strict;
    public final String defaultAsString;
    public final Object defaultValue;
    public final Class<?> type;
    private final Method validator;

    public ParsedRule(Field field, CarpetRule annotation) {
        this.field = field;
        this.field.setAccessible(true);
        this.name = annotation.name().isEmpty() ? field.getName() : annotation.name();
        this.desc = annotation.desc();
        this.extra = Collections.unmodifiableList(Arrays.asList(annotation.extra()));
        this.categories = Collections.unmodifiableList(Arrays.asList(annotation.category()));
        this.strict = annotation.strict();
        this.type = field.getType();
        try {
            this.defaultValue = field.get(null);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot read default value of rule " + this.name, e);
        }
        this.defaultAsString = String.valueOf(this.defaultValue);
        if (annotation.options().length > 0) {
            this.options = Collections.unmodifiableList(Arrays.asList(annotation.options()));
        } else if (this.type == boolean.class) {
            this.options = Collections.unmodifiableList(Arrays.asList("true", "false"));
        } else {
            this.options = Collections.singletonList(this.defaultAsString);
        }
        if (!annotation.validator().isEmpty()) {
            try {
                Method m = field.getDeclaringClass().getDeclaredMethod(annotation.validator(), String.class);
                m.setAccessible(true);
                this.validator = m;
            } catch (NoSuchMethodException e) {
                throw new IllegalStateException("Missing validator " + annotation.validator() + " for rule " + this.name, e);
            }
        } else {
            this.validator = null;
        }
    }

    public String getAsString() {
        try {
            return String.valueOf(field.get(null));
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot read rule " + name, e);
        }
    }

    public boolean isDefault() {
        return getAsString().equalsIgnoreCase(defaultAsString);
    }

    public boolean hasCategory(String categoryName) {
        String target = categoryName.toLowerCase(Locale.ENGLISH);
        for (RuleCategory category : categories) {
            if (category.name().toLowerCase(Locale.ENGLISH).equals(target)) {
                return true;
            }
        }
        return false;
    }

    public void resetToDefault() {
        try {
            field.set(null, defaultValue);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot reset rule " + name, e);
        }
    }

    public boolean set(String rawValue) {
        if (rawValue == null) {
            return false;
        }
        String value = rawValue.trim();
        if (validator != null) {
            try {
                Object result = validator.invoke(null, value);
                if (result instanceof Boolean && !((Boolean) result)) {
                    return false;
                }
            } catch (ReflectiveOperationException e) {
                return false;
            }
        }
        if (strict && !options.isEmpty()) {
            String matched = null;
            for (String option : options) {
                if (option.equalsIgnoreCase(value)) {
                    matched = option;
                    break;
                }
            }
            if (matched == null) {
                return false;
            }
            value = matched;
        }
        try {
            if (type == boolean.class) {
                if (!"true".equalsIgnoreCase(value) && !"false".equalsIgnoreCase(value)) {
                    return false;
                }
                field.setBoolean(null, Boolean.parseBoolean(value));
                return true;
            }
            if (type == int.class) {
                field.setInt(null, Integer.parseInt(value));
                return true;
            }
            if (type == double.class) {
                field.setDouble(null, Double.parseDouble(value));
                return true;
            }
            if (type == String.class) {
                field.set(null, value);
                return true;
            }
            return false;
        } catch (IllegalAccessException | NumberFormatException e) {
            return false;
        }
    }
}
