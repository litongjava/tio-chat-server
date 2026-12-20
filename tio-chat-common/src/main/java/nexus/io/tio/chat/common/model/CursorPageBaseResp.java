package nexus.io.tio.chat.common.model;

import java.util.ArrayList;
import java.util.List;

import nexus.io.model.page.CursorPage;

/**
 * 游标分页响应
 */
public class CursorPageBaseResp<T> extends CursorPage<T> {
  private static final long serialVersionUID = 1L;

  public CursorPageBaseResp() {
  }

  public CursorPageBaseResp(String cursor, Boolean isLast, List<T> list, Long total) {
    super(cursor, isLast, list, total);
  }

  public static <T> CursorPageBaseResp<T> empty() {
    return new CursorPageBaseResp<>(null, true, new ArrayList<>(), 0L);
  }
}
