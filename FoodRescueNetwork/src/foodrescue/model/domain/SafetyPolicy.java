package foodrescue.model.domain;

import java.io.Serializable;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

/**
 * Primary owner: Sonal Gabburi (City Health). Categories compare without regard to case.
 * Shared dependency: the other three enterprises consult this policy via SafetyService.
 */
public final class SafetyPolicy implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Set<String> prohibitedCategories = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

    public Set<String> getProhibitedCategories() {
        return Collections.unmodifiableSet(prohibitedCategories);
    }

    public boolean isProhibited(String category) {
        return prohibitedCategories.contains(ModelValues.text(category, "Category"));
    }

    public void prohibit(String category) {
        prohibitedCategories.add(ModelValues.text(category, "Category"));
    }

    public void allow(String category) {
        prohibitedCategories.remove(ModelValues.text(category, "Category"));
    }
}
