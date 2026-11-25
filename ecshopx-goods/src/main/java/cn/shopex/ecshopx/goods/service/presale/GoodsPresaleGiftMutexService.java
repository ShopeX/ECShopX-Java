package cn.shopex.ecshopx.goods.service.presale;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.promotions.service.ItemCreatePromotionGuardService;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * 预售 × 赠品互斥服务（ECX-10835 / F-210）。
 *
 * <p>双条件（摸底 §15.3 倾向乙落地方案）：SKU 赠品标记 is_gift=1 或被未结束满赠活动
 * （promotions_marketing_activity_items marketing_type=full_gift，end_time ≥ now，摸底 §15.2 时间窗口口径）
 * 引用，均视为「赠品开启」。AC-004 初始化：is_gift 列 V1 已存在（DEFAULT 0），
 * 不动存量满赠活动数据（R7），初始化审计见 V20261106150000 migration。
 */
@Service
public class GoodsPresaleGiftMutexService {

	private final GoodsPresaleConfigRepository presaleConfigRepository;

	private final ItemsRepository itemsRepository;

	private final ItemCreatePromotionGuardService promotionGuardService;

	public GoodsPresaleGiftMutexService(
			GoodsPresaleConfigRepository presaleConfigRepository,
			ItemsRepository itemsRepository,
			ItemCreatePromotionGuardService promotionGuardService) {
		this.presaleConfigRepository = presaleConfigRepository;
		this.itemsRepository = itemsRepository;
		this.promotionGuardService = promotionGuardService;
	}

	/**
	 * 开启预售前互斥：SKU 赠品标记（F-210）+ 黑名单促销/秒杀/拼团/套餐/砍价未结束引用（ECX-11325，硬拒绝）。
	 */
	public void assertCanEnablePresale(long companyId, long goodsId) {
		List<Items> skus = itemsRepository.listByCompanyIdAndGoodsId(companyId, goodsId, false);
		boolean giftFlagOn = skus.stream().anyMatch(it -> Boolean.TRUE.equals(it.getIsGift()));
		if (giftFlagOn) {
			throw new ResourceException("当前商品已开启赠品，请先关闭赠品后再开启预售");
		}
		List<Long> itemIds = skus.stream().map(Items::getItemId).toList();
		int now = (int) Instant.now().getEpochSecond();
		// 兼容 F-210 文案：仅满赠主品引用时仍提示关闭赠品
		if (promotionGuardService.hasActiveFullGiftBinding(companyId, itemIds, now)) {
			throw new ResourceException("当前商品已开启赠品，请先关闭赠品后再开启预售");
		}
		promotionGuardService.assertNoBlockingPromotionsForEnablePresale(
				companyId, itemIds, List.of(goodsId), now);
	}

	/** AC-002/AC-003：开启/批量开启赠品前的预售互斥校验（服务端原子拒绝，不部分更新）。 */
	public void assertCanEnableGift(long companyId, long goodsId) {
		Set<Long> active = presaleConfigRepository.findActivePresaleGoodsIds(companyId, List.of(goodsId));
		if (!active.isEmpty()) {
			throw new ResourceException("预售商品不支持设置为赠品，请先关闭预售");
		}
	}
}
