package ph.com.guanzongroup.cas.param.form;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A read-only table under the fields (e.g. the other conversions of a unit). */
public final class RelatedList {

    private final String title;
    private final List<String> headers;
    private final List<List<String>> rows = new ArrayList<>();

    public RelatedList(String fsTitle, List<String> faHeaders) {
        title = fsTitle;
        headers = new ArrayList<>(faHeaders);
    }

    public RelatedList add(List<String> faRow) {
        rows.add(new ArrayList<>(faRow));
        return this;
    }

    public String getTitle() {
        return title;
    }

    public List<String> getHeaders() {
        return Collections.unmodifiableList(headers);
    }

    public List<List<String>> getRows() {
        return Collections.unmodifiableList(rows);
    }
}
