package cn.shopex.ecshopx.goods.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import cn.shopex.ecshopx.common.mybatis.metadata.MpField;
import cn.shopex.ecshopx.common.mybatis.metadata.MpId;
import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex;
import cn.shopex.ecshopx.common.mybatis.metadata.MpTable;

/**
 * 商品级预售配置（ECX-10653）。
 *
 * <p>一行一商品（company_id + goods_id 唯一）。预售开关关闭时保留历史配置字段，
 * 切换开关不清空数据（F-205 AC-004）。不创建任何独立预售活动记录（F-201 AC-004）。
 */
@Data
@MpTable(
		value = "goods_presale_config",
		comment = "商品级预售配置(ECX-10653)",
		indexes = {@MpIndex(name = "idx_goods_presale_company_id", columns = {"company_id"})},
		uniqueIndexes = {@MpIndex(name = "uk_goods_presale_company_goods", columns = {"company_id", "goods_id"})})
@EqualsAndHashCode
public class GoodsPresaleConfig {

	/** id */
	@MpId(value = "id", type = IdType.AUTO, columnType = "bigint", comment = "id")
	private Long id;

	/** 公司ID */
	@MpField(value = "company_id", columnType = "bigint", comment = "公司ID")
	private Long companyId;

	/** 产品ID(SPU) */
	@MpField(value = "goods_id", columnType = "bigint", comment = "产品ID(SPU)")
	private Long goodsId;

	/** 预售开关 */
	@MpField(value = "enabled", columnType = "boolean", comment = "预售开关", defaultValue = "0")
	private Boolean enabled = Boolean.FALSE;

	/** 预售方式 full=全款预售 deposit=定金预售 */
	@MpField(value = "presale_type", columnType = "string", length = 15, comment = "预售方式 full=全款预售 deposit=定金预售", defaultValue = "full")
	private String presaleType = "full";

	/** 定金收取方式 ratio=按比例 amount=按金额(仅定金预售) */
	@MpField(value = "deposit_mode", columnType = "string", length = 15, nullable = true, comment = "定金收取方式 ratio=按比例 amount=按金额")
	private String depositMode;

	/** 定金比例枚举 10/20/30/40/50(仅按比例) */
	@MpField(value = "deposit_ratio", columnType = "integer", nullable = true, comment = "定金比例枚举 10/20/30/40/50")
	private Integer depositRatio;

	/** 定金金额,单位分(仅按金额) */
	@MpField(value = "deposit_amount", columnType = "integer", nullable = true, comment = "定金金额,单位分")
	private Integer depositAmount;

	/** 定金可退,默认不可退(仅定金预售) */
	@MpField(value = "deposit_refundable", columnType = "boolean", comment = "定金可退,默认不可退", defaultValue = "0")
	private Boolean depositRefundable = Boolean.FALSE;

	/** 定金支付开始时间,epoch秒 */
	@MpField(value = "deposit_start", columnType = "integer", nullable = true, comment = "定金支付开始时间")
	private Integer depositStart;

	/** 定金支付截止时间,epoch秒 */
	@MpField(value = "deposit_end", columnType = "integer", nullable = true, comment = "定金支付截止时间")
	private Integer depositEnd;

	/** 尾款支付开始时间,epoch秒 */
	@MpField(value = "tail_start", columnType = "integer", nullable = true, comment = "尾款支付开始时间")
	private Integer tailStart;

	/** 尾款支付截止时间,epoch秒 */
	@MpField(value = "tail_end", columnType = "integer", nullable = true, comment = "尾款支付截止时间")
	private Integer tailEnd;

	/** 全款支付开始时间,epoch秒(仅全款预售) */
	@MpField(value = "full_start", columnType = "integer", nullable = true, comment = "全款支付开始时间")
	private Integer fullStart;

	/** 全款支付截止时间,epoch秒(仅全款预售) */
	@MpField(value = "full_end", columnType = "integer", nullable = true, comment = "全款支付截止时间")
	private Integer fullEnd;

	/** 发货规则 specified_date=指定日期 tail_days=尾款后N天 */
	@MpField(value = "ship_rule", columnType = "string", length = 15, nullable = true, comment = "发货规则 specified_date=指定日期 tail_days=尾款后N天")
	private String shipRule;

	/** 指定发货日期,epoch秒 */
	@MpField(value = "ship_date", columnType = "integer", nullable = true, comment = "指定发货日期")
	private Integer shipDate;

	/** 尾款后发货天数1~90 */
	@MpField(value = "ship_days", columnType = "integer", nullable = true, comment = "尾款后发货天数1~90")
	private Integer shipDays;

	/** 限购开关 */
	@MpField(value = "limit_enabled", columnType = "boolean", comment = "限购开关", defaultValue = "0")
	private Boolean limitEnabled = Boolean.FALSE;

	/** 限购数量1~9999 */
	@MpField(value = "limit_num", columnType = "integer", nullable = true, comment = "限购数量1~9999")
	private Integer limitNum;

	/** 特定用户购买开关（开启时 memberLevels 至少 1 个，F-204 AC-002） */
	@MpField(value = "special_user_only", columnType = "boolean", comment = "特定用户购买开关", defaultValue = "0")
	private Boolean specialUserOnly = Boolean.FALSE;

	/** 可购买会员等级ID列表JSON */
	@MpField(value = "grade_ids", columnType = "text", nullable = true, comment = "可购买会员等级ID列表JSON")
	private String gradeIds;

	/** 预售结束处理 normal_sale=正常售卖 offline=商品下架 */
	@MpField(value = "end_action", columnType = "string", length = 15, comment = "预售结束处理 normal_sale=正常售卖 offline=商品下架", defaultValue = "normal_sale")
	private String endAction = "normal_sale";

	/** 预售结束状态 running=进行中 ended=已结束 failed=重试耗尽（结束 job 幂等标记） */
	@MpField(value = "end_status", columnType = "string", length = 15, comment = "预售结束状态 running=进行中 ended=已结束 failed=重试耗尽", defaultValue = "running")
	private String endStatus = "running";

	/** 预售结束时间 */
	@MpField(value = "ended_at", columnType = "integer", nullable = true, comment = "预售结束时间")
	private Integer endedAt;

	/** 结束处理连续失败次数（达阈值停止自动重试） */
	@MpField(value = "fail_count", columnType = "integer", comment = "结束处理连续失败次数", defaultValue = "0")
	private Integer failCount = 0;

	/** 结束处理最后一次失败原因 */
	@MpField(value = "last_error", columnType = "string", length = 500, nullable = true, comment = "结束处理最后一次失败原因")
	private String lastError;

	/** 创建时间 */
	@MpField(value = "created", columnType = "integer", comment = "创建时间")
	private Integer created;

	/** 更新时间 */
	@MpField(value = "updated", columnType = "integer", nullable = true, comment = "更新时间")
	private Integer updated;
}
