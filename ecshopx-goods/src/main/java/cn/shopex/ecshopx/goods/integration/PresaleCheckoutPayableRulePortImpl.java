package cn.shopex.ecshopx.goods.integration;

import cn.shopex.ecshopx.common.order.normal.PresaleCheckoutPayableRule;
import cn.shopex.ecshopx.common.order.normal.PresaleCheckoutPayableRulePort;
import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class PresaleCheckoutPayableRulePortImpl implements PresaleCheckoutPayableRulePort {

	private final GoodsPresaleConfigRepository presaleConfigRepository;

	public PresaleCheckoutPayableRulePortImpl(GoodsPresaleConfigRepository presaleConfigRepository) {
		this.presaleConfigRepository = presaleConfigRepository;
	}

	@Override
	public Optional<PresaleCheckoutPayableRule> findRule(long companyId, long goodsId) {
		if (companyId <= 0 || goodsId <= 0) {
			return Optional.empty();
		}
		GoodsPresaleConfig config = presaleConfigRepository.findByCompanyAndGoods(companyId, goodsId);
		if (config == null || !Boolean.TRUE.equals(config.getEnabled()) || !"running".equals(config.getEndStatus())) {
			return Optional.empty();
		}
		String type = config.getPresaleType();
		if (type == null || type.isBlank()) {
			return Optional.empty();
		}
		return Optional.of(new PresaleCheckoutPayableRule(
				type.trim(),
				config.getDepositMode(),
				config.getDepositRatio(),
				config.getDepositAmount()));
	}
}