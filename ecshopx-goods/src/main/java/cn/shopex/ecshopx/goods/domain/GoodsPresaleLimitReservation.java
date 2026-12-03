package cn.shopex.ecshopx.goods.domain;

import cn.shopex.ecshopx.common.mybatis.metadata.MpField;
import cn.shopex.ecshopx.common.mybatis.metadata.MpId;
import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex;
import cn.shopex.ecshopx.common.mybatis.metadata.MpTable;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 预售会员限购占坑行（ECX-11608），一单一行。 */
@Data
@MpTable(
		value = "goods_presale_limit_reservation",
		comment = "预售会员限购占坑(ECX-11608)",
		indexes = {
			@MpIndex(
					name = "ix_presale_limit_reservation_user_goods",
					columns = {"company_id", "user_id", "goods_id", "status"})
		},
		uniqueIndexes = {@MpIndex(name = "uk_presale_limit_reservation_order", columns = {"company_id", "order_id"})})
@EqualsAndHashCode
public class GoodsPresaleLimitReservation {

	public static final String STATUS_RESERVED = "RESERVED";
	public static final String STATUS_CONSUMED = "CONSUMED";
	public static final String STATUS_RELEASED = "RELEASED";

	@MpId(value = "id", type = IdType.AUTO, columnType = "bigint", comment = "id")
	private Long id;

	@MpField(value = "company_id", columnType = "bigint", comment = "公司ID")
	private Long companyId;

	@MpField(value = "user_id", columnType = "bigint", comment = "会员ID")
	private Long userId;

	@MpField(value = "goods_id", columnType = "bigint", comment = "产品SPU ID")
	private Long goodsId;

	@MpField(value = "order_id", columnType = "bigint", comment = "订单号")
	private Long orderId;

	@MpField(value = "qty", columnType = "int", comment = "占用件数")
	private Integer qty;

	@MpField(value = "status", columnType = "string", length = 16, comment = "RESERVED|CONSUMED|RELEASED")
	private String status;

	@MpField(value = "created", columnType = "int", comment = "创建时间")
	private Integer created;

	@MpField(value = "updated", columnType = "int", comment = "更新时间")
	private Integer updated;
}