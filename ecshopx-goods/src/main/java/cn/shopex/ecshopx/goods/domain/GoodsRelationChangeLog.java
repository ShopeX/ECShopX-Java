package cn.shopex.ecshopx.goods.domain;

import cn.shopex.ecshopx.common.mybatis.metadata.MpField;
import cn.shopex.ecshopx.common.mybatis.metadata.MpId;
import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex;
import cn.shopex.ecshopx.common.mybatis.metadata.MpTable;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;

/** 商品关系变更日志（F-209/210/211 共用审计，ECX-10832）。 */
@Data
@MpTable(
		value = "goods_relation_change_log",
		comment = "商品关系变更日志(ECX-10653)",
		indexes = {
			@MpIndex(name = "idx_company_goods", columns = {"company_id", "goods_id"}),
			@MpIndex(name = "idx_relation_type", columns = {"relation_type"})
		})
public class GoodsRelationChangeLog {

	/** id */
	@MpId(value = "id", type = IdType.AUTO, columnType = "bigint", comment = "id")
	private Long id;

	/** 公司ID */
	@MpField(value = "company_id", columnType = "bigint", comment = "公司ID")
	private Long companyId;

	/** 商品ID(SPU) */
	@MpField(value = "goods_id", columnType = "bigint", comment = "商品ID(SPU)")
	private Long goodsId;

	/** 关系类型 recommend=推荐 gift=赠品 limit=限购活动 end_process=预售结束处理 */
	@MpField(value = "relation_type", columnType = "string", length = 30, comment = "关系类型 recommend=推荐 gift=赠品 limit=限购活动 end_process=预售结束处理")
	private String relationType;

	/** 动作 removed=移除 blocked=拦截 restored=恢复 cleared=清零 init=初始化 */
	@MpField(value = "action", columnType = "string", length = 30, comment = "动作 removed=移除 blocked=拦截 restored=恢复 cleared=清零 init=初始化")
	private String action;

	/** 引用对象(规则ID/名称、活动ID/名称等) */
	@MpField(value = "target_ref", columnType = "string", length = 200, nullable = true, comment = "引用对象(规则ID/名称、活动ID/名称等)")
	private String targetRef;

	/** 方向 main=主商品 candidate=候选商品 */
	@MpField(value = "direction", columnType = "string", length = 30, nullable = true, comment = "方向 main=主商品 candidate=候选商品")
	private String direction;

	/** 操作人ID(系统动作为NULL) */
	@MpField(value = "operator_id", columnType = "bigint", nullable = true, comment = "操作人ID(系统动作为NULL)")
	private Long operatorId;

	/** 原因 */
	@MpField(value = "reason", columnType = "string", length = 200, nullable = true, comment = "原因")
	private String reason;

	/** 结果 success/failed/skipped */
	@MpField(value = "result", columnType = "string", length = 30, comment = "结果 success/failed/skipped")
	private String result;

	/** 创建时间 */
	@MpField(value = "created", columnType = "integer", comment = "创建时间")
	private Integer created;
}
