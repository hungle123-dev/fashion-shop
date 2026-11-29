package com.fashionshop.catalog.listing.domain.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Thứ tự chung của các size trong facet size (SRS-CAT-11). Shop không có bảng thứ tự size toàn cục: {@code size_sort}
 * chỉ là vị trí size trong danh sách của <b>từng màu</b>. Màu Navy thiếu S thì M đứng đầu, nên lấy "vị trí nhỏ nhất"
 * sẽ xếp M ngang S.
 *
 * <p>Mỗi màu cho biết vài cặp "đứng trước" (Đen: S trước M, M trước L...). Ghép mọi cặp lại thành một đồ thị có
 * hướng; thứ tự chung là một <b>sắp xếp tô-pô</b> của đồ thị (thuật toán Kahn: lần lượt lấy size không còn size nào
 * phải đứng trước nó).
 *
 * <p>Khi nhiều size cùng lấy được, ưu tiên size <b>vừa mới</b> lấy được (đi theo chiều sâu), rồi tới size xuất hiện
 * sớm hơn: nhờ vậy cả nhóm S, M, L, XL đi liền nhau rồi mới tới nhóm 29, 30 hay 39, 40. Dữ liệu mâu thuẫn tạo vòng
 * (màu này S trước M, màu kia M trước S) thì phá vòng bằng size xuất hiện sớm nhất, để luôn ra đủ size.
 */
public final class SizeOrder {

    private SizeOrder() {}

    /**
     * @param sequences danh sách size của từng màu, mỗi danh sách theo thứ tự hiển thị của màu đó; danh sách đứng
     *     trước thắng khi phải chọn giữa các size chưa so được với nhau
     */
    public static List<String> merge(List<List<String>> sequences) {
        Map<String, Integer> firstSeen = new LinkedHashMap<>();
        Map<String, Set<String>> after = new HashMap<>();
        Map<String, Integer> pending = new HashMap<>(); // số size còn phải đứng trước
        for (List<String> sequence : sequences) {
            for (int i = 0; i < sequence.size(); i++) {
                String size = sequence.get(i);
                firstSeen.putIfAbsent(size, firstSeen.size());
                pending.putIfAbsent(size, 0);
                if (i > 0) {
                    String before = sequence.get(i - 1);
                    if (!before.equals(size)
                            && after.computeIfAbsent(before, k -> new LinkedHashSet<>())
                                    .add(size)) {
                        pending.merge(size, 1, Integer::sum);
                    }
                }
            }
        }
        Comparator<String> bySeen = Comparator.comparing(firstSeen::get);

        Set<String> remaining = new LinkedHashSet<>(firstSeen.keySet());
        Deque<String> ready = new ArrayDeque<>(
                remaining.stream().filter(size -> pending.get(size) == 0).toList());
        List<String> order = new ArrayList<>(remaining.size());
        while (!remaining.isEmpty()) {
            String pick = ready.isEmpty()
                    ? remaining.iterator().next() // có vòng: phá bằng size sớm nhất còn lại
                    : ready.pollFirst();
            if (!remaining.remove(pick)) {
                continue; // đã lấy lúc phá vòng
            }
            order.add(pick);
            List<String> nowReady = new ArrayList<>();
            for (String next : after.getOrDefault(pick, Set.of())) {
                if (remaining.contains(next) && pending.merge(next, -1, Integer::sum) == 0) {
                    nowReady.add(next);
                }
            }
            // Đẩy lên đầu hàng đợi, giữ thứ tự xuất hiện giữa các size cùng mới sẵn sàng
            nowReady.sort(bySeen.reversed());
            nowReady.forEach(ready::addFirst);
        }
        return order;
    }
}
