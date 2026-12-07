/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.reservation.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；预约记录列表成功信封（标准 ApiResult，reservation front
 * ReservationController.getRecordList → ReservationWxappRecordListQueryService.query）。
 *
 * <p>证据：data 恒 **2 键 {total_count, list}**；total_count 为 **Integer**（Long.intValue）。
 * 查询：reservation_record 按 company_id + user_id（**不过滤 status**，含 cancel/system），
 * **agreement_date DESC → to_shop_time ASC**；total_count=0 时提前返回 list=[]。
 *
 * <p>**pageSize 缺省为 1**（不是常见的 10/20）；page 缺省 1；
 * 非整数或 &lt;1 静默回落各自默认值，**无上限校验**。
 *
 * <p>行 = {@code reservationRecordToMap} **22 键（camelCase）** +
 * **条件键 imageUrl**（资源等级图，按 resourceLevelId 命中时追加）。
 * 资源等级查询**只按 resource_level_id IN，不带 company_id，且只取前 100 条**。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "ReservationFrontRecordListSuccessEnvelope",
		description = "预约记录列表成功信封（data 恒 2 键；行 22 键 camelCase + 条件 imageUrl；pageSize 缺省 1）")
public class ReservationFrontRecordListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "预约记录分页（恒 2 键）")
	public ReservationFrontRecordListDataDoc data;

	@Schema(name = "ReservationFrontRecordListData")
	public static class ReservationFrontRecordListDataDoc {

		@Schema(description = "记录总数（**Integer**；company_id + user_id，**不过滤 status**）", example = "5")
		public Integer total_count;

		@Schema(description = "记录行（22 键 + 条件 imageUrl；agreement_date DESC → to_shop_time ASC；无数据 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "记录行（agreement_date DESC → to_shop_time ASC；无数据 → []）"),
				schema = @Schema(implementation = ReservationFrontRecordListRowDoc.class))
		public List<ReservationFrontRecordListRowDoc> list;
	}

	/** 行 22 键（reservationRecordToMap）+ 条件 imageUrl。 */
	@Schema(name = "ReservationFrontRecordListRow", description = "预约记录行（22 键 camelCase + 条件 imageUrl）")
	public static class ReservationFrontRecordListRowDoc {

		@Schema(description = "预约记录 ID", example = "9001")
		public Long recordId;

		@Schema(description = "公司 ID", example = "38")
		public Long companyId;

		@Schema(description = "门店 ID", example = "12")
		public Long shopId;

		@Schema(description = "门店名称", example = "示例门店")
		public String shopName;

		@Schema(description = "预约日期零点（Unix 秒；**列表主排序键 DESC**）", example = "1765296000")
		public Integer agreementDate;

		@Schema(description = "到店时刻（Unix 秒；**次排序键 ASC**）", example = "1765328400")
		public Integer toShopTime;

		@Schema(description = "开始时段文本（如 09:00）", example = "09:00")
		public String beginTime;

		@Schema(description = "结束时段文本（可 null）", example = "10:00", nullable = true)
		public String endTime;

		@Schema(
				description = "预约状态（**本列表不过滤**：cancel 取消 / to_the_shop 已到店 / not_to_shop 未到店 / "
						+ "success 预约成功 / system 系统占位）",
				example = "success",
				allowableValues = {"cancel", "to_the_shop", "not_to_shop", "success", "system"})
		public String status;

		@Schema(description = "预约数量（缺省 1）", example = "1")
		public Integer num;

		@Schema(description = "会员用户 ID", example = "102")
		public Long userId;

		@Schema(description = "会员名（取自 session username/nickname，缺省「会员」）", example = "张三")
		public String userName;

		@Schema(description = "性别（取自 session，缺省 0；可 null）", example = "0", nullable = true)
		public Integer sex;

		@Schema(description = "手机号（取自 session）", example = "13800000000")
		public String mobile;

		@Schema(description = "资源等级 ID（可 null）", example = "3", nullable = true)
		public Long resourceLevelId;

		@Schema(description = "资源等级名（可 null）", example = "高级理疗师", nullable = true)
		public String resourceLevelName;

		@Schema(description = "权益 ID（**无权益预约为 null**）", example = "501", nullable = true)
		public Long rightsId;

		@Schema(description = "权益名称（可 null）", example = "理疗次卡", nullable = true)
		public String rightsName;

		@Schema(description = "标签 ID（可 null）", example = "1", nullable = true)
		public Long labelId;

		@Schema(description = "标签名（可 null）", example = "示例标签", nullable = true)
		public String labelName;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
		public Integer updated;

		@Schema(
				description = "**条件键**：资源等级图片（resourceLevelId 命中 resource_level 前 100 条时追加；"
						+ "该查询**不带 company_id 条件**；未命中则本键不存在）",
				example = "https://cdn.example.com/level.jpg",
				nullable = true)
		public String imageUrl;
	}
}