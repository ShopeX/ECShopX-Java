package cn.shopex.ecshopx.goods.service.items;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.shopex.ecshopx.common.exception.ResourceException;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ItemsUrlKeyValidatorTest {

	@Test
	void resolveSaveAction_absentKey_returnsUnchanged() {
		Map<String, Object> params = Map.of("item_name", "OpenMove");
		ItemsUrlKeyValidator.SaveAction action = ItemsUrlKeyValidator.resolveSaveAction(params);
		assertEquals(ItemsUrlKeyValidator.SaveMode.UNCHANGED, action.mode());
		assertNull(action.urlKey());
	}

	@Test
	void resolveSaveAction_nullOrBlank_returnsClear() {
		Map<String, Object> nullMap = new HashMap<>();
		nullMap.put("url_key", null);
		assertEquals(
				ItemsUrlKeyValidator.SaveMode.CLEAR,
				ItemsUrlKeyValidator.resolveSaveAction(nullMap).mode());
		assertEquals(
				ItemsUrlKeyValidator.SaveMode.CLEAR,
				ItemsUrlKeyValidator.resolveSaveAction(Map.of("url_key", "")).mode());
		assertEquals(
				ItemsUrlKeyValidator.SaveMode.CLEAR,
				ItemsUrlKeyValidator.resolveSaveAction(Map.of("url_key", "   ")).mode());
	}

	@Test
	void resolveSaveAction_distributorOrSupplierGoods_ignoresUrlKey() {
		assertEquals(
				ItemsUrlKeyValidator.SaveMode.UNCHANGED,
				ItemsUrlKeyValidator.resolveSaveAction(
								Map.of("distributor_id", 129, "url_key", "openmove"))
						.mode());
		assertEquals(
				ItemsUrlKeyValidator.SaveMode.UNCHANGED,
				ItemsUrlKeyValidator.resolveSaveAction(
								Map.of("supplier_id", 8, "url_key", "INVALID UPPER"))
						.mode());
	}

	@Test
	void resolveSaveAction_validSlugs_returnsSetWithTrimmedValue() {
		var a1 = ItemsUrlKeyValidator.resolveSaveAction(Map.of("url_key", "  openmove  "));
		assertEquals(ItemsUrlKeyValidator.SaveMode.SET, a1.mode());
		assertEquals("openmove", a1.urlKey());

		var a2 = ItemsUrlKeyValidator.resolveSaveAction(Map.of("url_key", "open-run-pro-2"));
		assertEquals("open-run-pro-2", a2.urlKey());

		var a3 = ItemsUrlKeyValidator.resolveSaveAction(Map.of("url_key", "2026-openmove"));
		assertEquals("2026-openmove", a3.urlKey());
	}

	@Test
	void resolveSaveAction_rejectsPureDigitsInvalidCharsHyphensLengthAndReservedWords() {
		assertThrows(
				ResourceException.class,
				() -> ItemsUrlKeyValidator.resolveSaveAction(Map.of("url_key", "6763")));
		assertThrows(
				ResourceException.class,
				() -> ItemsUrlKeyValidator.resolveSaveAction(Map.of("url_key", "OpenMove")));
		assertThrows(
				ResourceException.class,
				() -> ItemsUrlKeyValidator.resolveSaveAction(Map.of("url_key", "-openmove")));
		assertThrows(
				ResourceException.class,
				() -> ItemsUrlKeyValidator.resolveSaveAction(Map.of("url_key", "openmove-")));
		assertThrows(
				ResourceException.class,
				() -> ItemsUrlKeyValidator.resolveSaveAction(Map.of("url_key", "open--move")));
		assertThrows(
				ResourceException.class,
				() -> ItemsUrlKeyValidator.resolveSaveAction(Map.of("url_key", "open_move")));
		assertThrows(
				ResourceException.class,
				() -> ItemsUrlKeyValidator.resolveSaveAction(Map.of("url_key", "a".repeat(101))));

		for (String reserved : ItemsUrlKeyReservedWords.ALL) {
			ResourceException ex =
					assertThrows(
							ResourceException.class,
							() -> ItemsUrlKeyValidator.resolveSaveAction(Map.of("url_key", reserved)));
			assertTrue(ex.getMessage().contains(reserved));
		}
	}

	@Test
	void normalizeForLookupOrNull_lowercasesValidAndRejectsInvalid() {
		assertEquals("openmove", ItemsUrlKeyValidator.normalizeForLookupOrNull(" OpenMove "));
		assertEquals("open-run-2", ItemsUrlKeyValidator.normalizeForLookupOrNull("Open-Run-2"));
		assertNull(ItemsUrlKeyValidator.normalizeForLookupOrNull(null));
		assertNull(ItemsUrlKeyValidator.normalizeForLookupOrNull("   "));
		assertNull(ItemsUrlKeyValidator.normalizeForLookupOrNull("6763"));
		assertNull(ItemsUrlKeyValidator.normalizeForLookupOrNull("filter"));
		assertNull(ItemsUrlKeyValidator.normalizeForLookupOrNull("batch"));
		assertNull(ItemsUrlKeyValidator.normalizeForLookupOrNull("null"));
		assertNull(ItemsUrlKeyValidator.normalizeForLookupOrNull("undefined"));
		assertNull(ItemsUrlKeyValidator.normalizeForLookupOrNull("open/move"));
		assertNull(ItemsUrlKeyValidator.normalizeForLookupOrNull("a".repeat(101)));
	}
}
