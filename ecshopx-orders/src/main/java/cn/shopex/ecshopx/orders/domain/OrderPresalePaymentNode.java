package cn.shopex.ecshopx.orders.domain;

import cn.shopex.ecshopx.common.mybatis.metadata.MpField;
import cn.shopex.ecshopx.common.mybatis.metadata.MpId;
import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex;
import cn.shopex.ecshopx.common.mybatis.metadata.MpTable;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;

/**
 * 预售订单支付节点（ECX-10653 / 10797）。一订单一节点类型一条（uk_order_node）。
 * 退款按节点逐条执行（10826），积分/储值分摊由 10824 写入 point_use/point_fee/deposit_use/deposit_fee。
 */
@Data
@MpTable(
		value = "orders_presale_payment_node",
		comment = "预售订单支付节点(ECX-10653)",
		indexes = {
			@MpIndex(name = "uk_order_node", columns = {"order_id", "node_type"}, unique = true),
			@MpIndex(name = "idx_company_id", columns = {"company_id"})
		})
public class OrderPresalePaymentNode {

	/** id */
	@MpId(value = "id", type = IdType.AUTO, columnType = "bigint", comment = "id")
	private Long id;

	/** 公司ID */
	@MpField(value = "company_id", columnType = "bigint", comment = "公司ID")
	private Long companyId;

	/** 订单号 */
	@MpField(value = "order_id", columnType = "bigint", length = 64, comment = "订单号")
	private Long orderId;

	/** 节点类型 deposit=定金 tail=尾款 full=全款 */
	@MpField(value = "node_type", columnType = "string", length = 15, comment = "节点类型 deposit=定金 tail=尾款 full=全款")
	private String nodeType;

	/** 节点应付金额,单位分 */
	@MpField(value = "amount", columnType = "integer", comment = "节点应付金额,单位分", defaultValue = "0")
	private Integer amount = 0;

	/** 积分抵扣使用积分 */
	@MpField(value = "point_use", columnType = "integer", comment = "积分抵扣使用积分", defaultValue = "0")
	private Integer pointUse = 0;

	/** 积分抵扣金额,单位分 */
	@MpField(value = "point_fee", columnType = "integer", comment = "积分抵扣金额,单位分", defaultValue = "0")
	private Integer pointFee = 0;

	/** 储值抵扣使用金额,单位分 */
	@MpField(value = "deposit_use", columnType = "integer", comment = "储值抵扣使用金额,单位分", defaultValue = "0")
	private Integer depositUse = 0;

	/** 储值抵扣金额(冗余记节点),单位分 */
	@MpField(value = "deposit_fee", columnType = "integer", comment = "储值抵扣金额(冗余记节点),单位分", defaultValue = "0")
	private Integer depositFee = 0;

	/** 支付状态 NOTPAY=待付 PAYED=已付 */
	@MpField(value = "pay_status", columnType = "string", length = 15, comment = "支付状态 NOTPAY=待付 PAYED=已付", defaultValue = "NOTPAY")
	private String payStatus = "NOTPAY";

	/** 支付完成时间,epoch秒 */
	@MpField(value = "pay_time", columnType = "integer", nullable = true, comment = "支付完成时间,epoch秒")
	private Integer payTime;

	/** 对应渠道支付单 trade_id；有现金应付时支付成功必写，退款按节点拆单用 */
	@MpField(value = "trade_id", columnType = "string", length = 64, nullable = true, comment = "对应渠道支付单trade_id")
	private String tradeId;

	/**
	 * 节点退款态。空/NONE 未退；PROCESSING 退款中（含已审待打款）；SUCCESS 已退成功。
	 * 用于后管「退定金」露出与防重复补退。
	 */
	@MpField(value = "refund_status", columnType = "string", length = 20, nullable = true, comment = "节点退款态 NONE/PROCESSING/SUCCESS")
	private String refundStatus;

	/** 创建时间 */
	@MpField(value = "created", columnType = "integer", comment = "创建时间")
	private Integer created;

	/** 更新时间 */
	@MpField(value = "updated", columnType = "integer", nullable = true, comment = "更新时间")
	private Integer updated;
}
