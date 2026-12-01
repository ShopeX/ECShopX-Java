package cn.shopex.ecshopx.goods.mapper.inventoryrule;

import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverrideGoods;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InventoryRuleOverrideGoodsMapper extends BaseMapper<InventoryRuleOverrideGoods> {

	long countRuleGoods(
			@Param("companyId") long companyId,
			@Param("ruleId") long ruleId,
			@Param("itemName") String itemName,
			@Param("goodsBn") String goodsBn);

	List<InventoryRuleOverrideGoodsRow> selectRuleGoods(
			@Param("companyId") long companyId,
			@Param("ruleId") long ruleId,
			@Param("itemName") String itemName,
			@Param("goodsBn") String goodsBn,
			@Param("offset") long offset,
			@Param("limit") int limit);
}