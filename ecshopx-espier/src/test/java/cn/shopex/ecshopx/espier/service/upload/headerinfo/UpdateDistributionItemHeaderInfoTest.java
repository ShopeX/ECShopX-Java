package cn.shopex.ecshopx.espier.service.upload.headerinfo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.shopex.ecshopx.espier.service.upload.EspierUploadHeaderCatalog;
import cn.shopex.ecshopx.espier.service.upload.UploadHeaderColumnInfo;
import cn.shopex.ecshopx.espier.service.upload.UploadHeaderTitle;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class UpdateDistributionItemHeaderInfoTest {

	@Test
	@DisplayName("导入模板不含是否总部发货；是否上架必填；店铺ID/号仍二选一")
	void templateDropsIsTotalStoreAndRequiresOnsale() {
		Map<String, UploadHeaderColumnInfo> info = UpdateDistributionItemHeaderInfo.map();
		assertFalse(info.containsKey("是否总部发货"));
		assertFalse(info.get("店铺ID").isNeed());
		assertFalse(info.get("店铺号").isNeed());
		assertTrue(info.get("是否上架").isNeed());
		assertFalse(info.get("商品库存").isNeed());
		assertFalse(info.get("商品价格").isNeed());
		assertFalse(info.get("商品库存").remarks().contains("总部发货"));
		assertFalse(info.get("商品价格").remarks().contains("总部发货"));

		UploadHeaderTitle title = EspierUploadHeaderCatalog.UPDATE_DISTRIBUTION_ITEM();
		assertFalse(title.all().containsKey("是否总部发货"));
		assertFalse(title.all().containsValue("is_total_store"));
		assertEquals("is_onsale", title.isNeed().get("是否上架"));
		assertEquals("item_store", title.all().get("商品库存"));
		assertEquals("item_price", title.all().get("商品价格"));
	}
}
