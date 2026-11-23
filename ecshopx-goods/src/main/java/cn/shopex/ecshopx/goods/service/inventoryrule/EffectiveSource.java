package cn.shopex.ecshopx.goods.service.inventoryrule;

/**
 * 云店线上渠道生效库存来源（ECX-11188，F-235）。
 *
 * @param storeEnabled     线上门店库存启用（distributor_items 池）
 * @param warehouseEnabled 线上仓库库存启用（items 池）
 * @param storeFirst       双来源时的扣减优先级（true=门店优先；false=仓库优先）
 * @param source           规则来源：custom=门店+商品覆盖规则；global=店铺全局规则
 */
public record EffectiveSource(boolean storeEnabled, boolean warehouseEnabled, boolean storeFirst, String source) {

	public static final String SOURCE_CUSTOM = "custom";

	public static final String SOURCE_GLOBAL = "global";

	/** 双来源（需要两段式优先扣减）判定 */
	public boolean isDualSource() {
		return storeEnabled && warehouseEnabled;
	}

	/** 线下仓库可售（F-236：仓库开关开启时才有仓库库存参与） */
	public boolean offlineWarehouseSellable() {
		return warehouseEnabled;
	}
}
