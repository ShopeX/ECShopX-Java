package cn.shopex.ecshopx.goods.service.presale;

import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Repository;

/** SKU 最低销售价查询端口实现：查 items 表全部 SKU 取 price 最小值（ECX-10816）。 */
@Repository
public class GoodsPresaleItemsSkuPricePort implements GoodsPresaleSkuPricePort {

	private final ItemsMapper mapper;

	public GoodsPresaleItemsSkuPricePort(ItemsMapper mapper) {
		this.mapper = mapper;
	}

	@Override
	public Integer minSalePrice(long companyId, long goodsId) {
		List<Items> rows = mapper.selectList(new LambdaQueryWrapper<Items>()
				.select(Items::getPrice)
				.eq(Items::getCompanyId, companyId)
				.eq(Items::getGoodsId, goodsId));
		return rows.stream()
				.map(Items::getPrice)
				.filter(Objects::nonNull)
				.min(Integer::compareTo)
				.orElse(null);
	}
}
