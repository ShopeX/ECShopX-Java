package cn.shopex.ecshopx.goods.repository;

import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.mapper.GoodsPresaleConfigMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Repository;

/** 商品级预售配置仓储（ECX-10653）。一行一商品：company_id + goods_id 唯一。 */
@Repository
public class GoodsPresaleConfigRepository {

	private final GoodsPresaleConfigMapper mapper;

	public GoodsPresaleConfigRepository(GoodsPresaleConfigMapper mapper) {
		this.mapper = mapper;
	}

	public GoodsPresaleConfig findByCompanyAndGoods(long companyId, long goodsId) {
		LambdaQueryWrapper<GoodsPresaleConfig> w = new LambdaQueryWrapper<>();
		w.eq(GoodsPresaleConfig::getCompanyId, companyId)
				.eq(GoodsPresaleConfig::getGoodsId, goodsId);
		return mapper.selectOne(w);
	}

	/** 新增或更新配置（upsert，保持一行一商品）。 */
	public void save(GoodsPresaleConfig config) {
		if (config.getId() == null) {
			mapper.insert(config);
		} else {
			mapper.updateById(config);
		}
	}
}
