package cn.shopex.ecshopx.common.order.normal;

/**
 * 结算预览用预售扣款规则（ECX-10824 补充：getFreightFee / getOrderTempInfo）。
 *
 * @param presaleType  deposit | full
 * @param depositMode  ratio | amount（仅定金预售）
 * @param depositRatio 10/20/…（比例模式）
 * @param depositAmount 固定定金分（金额模式）
 */
public record PresaleCheckoutPayableRule(
		String presaleType, String depositMode, Integer depositRatio, Integer depositAmount) {}