package cn.shopex.ecshopx.goods.service.items;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CheckoutOwnOccupySupportTest {

	@Test
	void sameItemIdsMatchEvenWhenCartQtyIncreased() {
		Map<String, Object> input = occupyInput(6773L, 1, 1, true);
		List<Map<String, Object>> lines = List.of(line(6773L, 2));

		assertTrue(CheckoutOwnOccupySupport.matchesCurrentGoods(input, lines));
		assertEquals(1, CheckoutOwnOccupySupport.addBack(0, input, lines, 6773L, "logistics"));
	}

	@Test
	void stampLinesWritesOccupyOnlyWhenItemIdsMatch() {
		Map<String, Object> input = occupyInput(6773L, 1, 1, true);
		Map<String, Object> matched = line(6773L, 1);
		Map<String, Object> other = line(100L, 1);
		List<Map<String, Object>> matchedLines = new ArrayList<>();
		matchedLines.add(matched);
		CheckoutOwnOccupySupport.stampLines(input, matchedLines);
		assertEquals(1, matched.get(CheckoutOwnOccupySupport.LINE_NUM));

		List<Map<String, Object>> changed = new ArrayList<>();
		changed.add(other);
		CheckoutOwnOccupySupport.stampLines(input, changed);
		assertEquals(null, other.get(CheckoutOwnOccupySupport.LINE_NUM));
	}

	private static Map<String, Object> occupyInput(long itemId, int num, int storePoolNum, boolean split) {
		Map<String, Object> occupy = new HashMap<>();
		occupy.put("item_id", itemId);
		occupy.put("num", num);
		occupy.put("store_pool_num", storePoolNum);
		occupy.put("store_pool_split_persisted", split);
		Map<String, Object> input = new HashMap<>();
		input.put(CheckoutOwnOccupySupport.ITEMS, List.of(occupy));
		return input;
	}

	private static Map<String, Object> line(long itemId, int num) {
		Map<String, Object> line = new HashMap<>();
		line.put("item_id", itemId);
		line.put("num", num);
		return line;
	}
}
