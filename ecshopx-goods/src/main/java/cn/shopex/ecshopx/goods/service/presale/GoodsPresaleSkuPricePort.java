package cn.shopex.ecshopx.goods.service.presale;

/** 预售定金上限校验用的 SKU 最低销售价查询端口（ECX-10816 / F-202 边界）。 */
public interface GoodsPresaleSkuPricePort {

	/**
	 * 返回该公司该 SPU 全部参与 SKU 的最低销售价（分）。
	 *
	 * <p>无 SKU 或价格数据缺失时返回 null（调用方跳过上限校验）。
	 */
	Integer minSalePrice(long companyId, long goodsId);
}
