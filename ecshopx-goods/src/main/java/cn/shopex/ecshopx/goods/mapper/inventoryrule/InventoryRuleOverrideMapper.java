package cn.shopex.ecshopx.goods.mapper.inventoryrule;

import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverride;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface InventoryRuleOverrideMapper extends BaseMapper<InventoryRuleOverride> {

	/** 公司级写锁（须在事务内调用）；无规则行时返回 null，不报错。 */
	@Select(
			"SELECT id FROM inventory_rule_override WHERE company_id = #{companyId} ORDER BY id LIMIT 1 FOR UPDATE")
	Long selectAnyIdForCompanyUpdate(@Param("companyId") long companyId);
}
