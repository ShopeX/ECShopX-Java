package cn.shopex.ecshopx.goods.mapper.inventoryrule;

import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverrideDistributor;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface InventoryRuleOverrideDistributorMapper extends BaseMapper<InventoryRuleOverrideDistributor> {

	long countRuleDistributors(@Param("companyId") long companyId, @Param("ruleId") long ruleId);

	List<InventoryRuleOverrideDistributorRow> selectRuleDistributors(
			@Param("companyId") long companyId,
			@Param("ruleId") long ruleId,
			@Param("offset") long offset,
			@Param("limit") int limit);
}
