package cn.shopex.ecshopx.orders.domain;

import cn.shopex.ecshopx.common.mybatis.metadata.MpField;
import cn.shopex.ecshopx.common.mybatis.metadata.MpId;
import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex;
import cn.shopex.ecshopx.common.mybatis.metadata.MpTable;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;

@Data
@MpTable(
		value = "orders_checkout_snapshots",
		comment = "结算快照",
		indexes = {
			@MpIndex(name = "idx_checkout_user_scope", columns = {"company_id", "user_id", "scope", "status"}),
			@MpIndex(name = "idx_checkout_trade", columns = {"trade_id"}),
			@MpIndex(name = "idx_checkout_expire", columns = {"status", "expire_at"})
		})
public class OrderCheckoutSnapshot {
	@MpId(value = "snapshot_id", type = IdType.INPUT, columnType = "bigint", comment = "结算快照号")
	private Long snapshotId;
	@MpField(value = "company_id", columnType = "bigint", comment = "企业ID")
	private Long companyId;
	@MpField(value = "user_id", columnType = "bigint", comment = "会员ID")
	private Long userId;
	@MpField(value = "scope", columnType = "string", length = 16, comment = "FRONT|SHOPADMIN")
	private String scope;
	@MpField(value = "status", columnType = "string", length = 32, comment = "快照状态")
	private String status;
	@MpField(value = "reserved_order_id", columnType = "bigint", comment = "预留正式订单号")
	private Long reservedOrderId;
	@MpField(value = "trade_id", columnType = "string", length = 64, nullable = true, comment = "当前支付单号")
	private String tradeId;
	@MpField(value = "pay_type", columnType = "string", length = 32, nullable = true, comment = "支付方式")
	private String payType;
	@MpField(value = "total_fee", columnType = "integer", comment = "应付金额分", defaultValue = "0")
	private Integer totalFee;
	@MpField(value = "expire_at", columnType = "bigint", comment = "支付等待截止Unix秒", defaultValue = "0")
	private Long expireAt;
	@MpField(value = "params_json", columnType = "mediumtext", nullable = true, comment = "提交参数JSON")
	private String paramsJson;
	@MpField(value = "order_data_json", columnType = "mediumtext", nullable = true, comment = "计价结果JSON")
	private String orderDataJson;
	@MpField(value = "created_at", columnType = "bigint", comment = "创建Unix秒")
	private Long createdAt;
	@MpField(value = "updated_at", columnType = "bigint", comment = "更新Unix秒")
	private Long updatedAt;
}