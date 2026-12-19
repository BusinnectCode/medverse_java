package medverse.schemas;

import medverse.Json;
import java.util.List;
import java.util.Map;

public class Page<T> {
    public List<T> list;
    public long totalList;
    public long totalPages;

    public static <T> Page<T> of(Class<T> type, Object raw) {
        Map<?, ?> m = (Map<?, ?>) raw;
        Page<T> page = new Page<>();
        page.list = Json.readList(type, m.get("list"));
        page.totalList = ((Number) m.get("total_list")).longValue();
        page.totalPages = ((Number) m.get("total_pages")).longValue();
        return page;
    }
}
