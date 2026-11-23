package cn.shopex.ecshopx.goods.domain.inventoryrule;

import cn.shopex.ecshopx.common.mybatis.metadata.MpField;
import cn.shopex.ecshopx.common.mybatis.metadata.MpId;
import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex;
import cn.shopex.ecshopx.common.mybatis.metadata.MpTable;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;

/**
 * 库存规则历史数据迁移留痕（ECX-11192/F-237）：每公司一条（uk company_id），
 * 记录迁移状态、产出计数与异常明细（AC-002 可追溯 / AC-003 留痕）。重复执行按此表幂等。
 */
@Data
@MpTable(
		value = "inventory_rule_migrate_log",
		comment = "库存规则历史数据迁移留痕",
		uniqueIndexes = {@MpIndex(name = "uk_inventory_rule_migrate_company", columns = {"company_id"})})
public class InventoryRuleMigrateLog {

	@MpId(value = "id", type = IdType.AUTO, columnType = "bigint")
	private Long id;

	@MpField(value = "company_id", columnType = "bigint", comment = "公司ID")
	private Long companyId;

	/** running / success / partial / failed */
	@MpField(value = "status", columnType = "string", length = 20, comment = "迁移状态", defaultValue = "running")
	private String status = "running";

	@MpField(value = "global_rule_id", columnType = "bigint", nullable = true, comment = "生成的全局规则ID")
	private Long globalRuleId;

	@MpField(value = "override_rule_count", columnType = "integer", comment = "生成的覆盖规则数", defaultValue = "0")
	private Integer overrideRuleCount = 0;

	@MpField(value = "pair_count", columnType = "integer", comment = "迁移的(门店,商品)对数", defaultValue = "0")
	private Integer pairCount = 0;

	@MpField(value = "skipped_count", columnType = "integer", comment = "冲突/撤店等跳过数", defaultValue = "0")
	private Integer skippedCount = 0;

	@MpField(value = "error_detail", columnType = "string", nullable = true, comment = "异常明细JSON")
	private String errorDetail;

	@MpField(value = "created", columnType = "integer")
	private Integer created;

	@MpField(value = "updated", columnType = "integer", nullable = true)
	private Integer updated;
}
