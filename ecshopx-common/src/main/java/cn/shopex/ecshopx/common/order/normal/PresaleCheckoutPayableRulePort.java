package cn.shopex.ecshopx.common.order.normal;

import java.util.Optional;

/** 读取商品预售扣款规则，供结算预览拆分定金/尾款（ECX-10824 补充）。 */
public interface PresaleCheckoutPayableRulePort {

	Optional<PresaleCheckoutPayableRule> findRule(long companyId, long goodsId);
}