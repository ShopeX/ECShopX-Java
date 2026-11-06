package cn.shopex.ecshopx.orders.service.normal.create;

/**
 * 预售节点运费口径（ECX-10829 / F-208，F-102/F-104 一致性口径）。
 *
 * <p>配送（快递）：定金预售运费全部落在尾款节点（定金节点恒 0，边界=不得在定金阶段重复收取）；
 * 全款预售运费落在全款节点。到店自提（ziti）：免收配送运费，全部节点 0。
 */
public final class PresaleFreightPolicy {

	/** 履约方式：express=快递配送 ziti=到店自提（null 按 express 处理）。 */
	public static final String DELIVERY_EXPRESS = "express";
	public static final String DELIVERY_ZITI = "ziti";

	private PresaleFreightPolicy() {
	}

	/**
	 * 计算节点运费。
	 *
	 * @param presaleType deposit=定金预售 full=全款预售
	 * @param deliveryType express/ziti
	 * @param freightFee  运费模板算出的运费（分，≥0）
	 * @return 各节点运费：deposit 预售返回 [定金节点运费, 尾款节点运费]；full 返回 [全款节点运费]
	 */
	public static int[] nodeFreight(String presaleType, String deliveryType, int freightFee) {
		int fee = Math.max(0, freightFee);
		boolean ziti = DELIVERY_ZITI.equals(deliveryType);
		if (ziti) {
			fee = 0;
		}
		if ("deposit".equals(presaleType)) {
			return new int[] {0, fee};
		}
		return new int[] {fee};
	}
}
