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
 * 仅 OpenAPI 文档；可用预约项目成功信封（标准 ApiResult，reservation front
 * ReservationController.getCanReservationRights → WxappCanReservationRightsQueryService.query
 * → OrdersReservationWxappCanRightsListPort.queryPage → RightsTimesCardRowFactory.toTimesCardRow）。
 *
 * <p>证据：data **恒 1 键 list**（**无 total_count** —— 端口虽返回 totalCount 但被丢弃）。
 *
 * <p>查询：orders_rights 按 company_id（+ user_id，可解析时）+ **status='valid'** +
 * **start_time ≤ now < end_time**，**end_time ASC** 分页。
 *
 * <p>**分页后再过滤**（因此 list 可能短于 pageSize，甚至为空，而页码仍按过滤前推进）：
 * <ul>
 *   <li>剔除 {@code is_valid=false} 的行；</li>
 *   <li>剔除 {@code can_reservation} 非真的行；</li>
 *   <li>限次卡（is_not_limit_num=2）且已有预约记录时，若剩余次数为 0 或 total_num ≤ 已预约数 → 置 is_valid=false 并剔除。</li>
 * </ul>
 * 已预约数统计**只取前 100 条** reservation_record（status ∈ system/success/not_to_shop/to_the_shop），
 * 因此超出 100 条时计数偏小。最终按 is_valid 稳定排序（本列表过滤后恒 true）。
 *
 * <p>行 = {@code toTimesCardRow} **18 键** + **条件键 label_id / label_name**（label_infos 首元素对应值非 null 时追加）。
 *
 * <p>副作用：无（只读 SELECT；手机号字段解密后输出）。
 */
@Schema(
		name = "ReservationFrontCanRightsSuccessEnvelope",
		description = "可用预约项目成功信封（data 恒 1 键 list，无 total_count；分页后再过滤）")
public class ReservationFrontCanRightsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public ReservationFrontCanRightsDataDoc data;

	@Schema(name = "ReservationFrontCanRightsData", description = "可用预约项目数据（恒 1 键 list）")
	public static class ReservationFrontCanRightsDataDoc {

		@Schema(description = "可预约权益行（**分页后过滤**，end_time ASC；无数据或全被过滤 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "可预约权益行（分页后过滤，end_time ASC；无数据 → []）"),
				schema = @Schema(implementation = ReservationFrontCanRightsRowDoc.class))
		public List<ReservationFrontCanRightsRowDoc> list;
	}

	/** 行 18 键（toTimesCardRow）+ 条件 label_id / label_name。 */
	@Schema(name = "ReservationFrontCanRightsRow", description = "可预约权益行（18 键 + 条件 label_id/label_name）")
	public static class ReservationFrontCanRightsRowDoc {

		@Schema(description = "权益 ID", example = "501")
		public Long rights_id;

		@Schema(description = "会员用户 ID", example = "102")
		public Long user_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(
				description = "是否可预约（**数值 1/0**，非布尔；本列表过滤后恒 1）",
				example = "1",
				allowableValues = {"0", "1"})
		public Integer can_reservation;

		@Schema(description = "权益名称", example = "理疗次卡")
		public String rights_name;

		@Schema(description = "权益副标题", example = "10 次装")
		public String rights_subname;

		@Schema(description = "权益来源", example = "order")
		public String rights_from;

		@Schema(description = "手机号（**DB 密文解密后输出**；无值 → 空串）", example = "13800000000")
		public String mobile;

		@Schema(description = "总次数（null → 0）", example = "10")
		public Long total_num;

		@Schema(description = "已消耗次数（null → 0）", example = "3")
		public Long total_consum_num;

		@Schema(description = "生效时间（Unix 秒）", example = "1765296000")
		public Integer start_time;

		@Schema(description = "失效时间（Unix 秒；**列表排序键 ASC**）", example = "1765555200")
		public Integer end_time;

		@Schema(description = "来源订单 ID（**字符串**；null → 空串）", example = "202311010001")
		public String order_id;

		@Schema(
				description = "标签数组（DB label_infos JSON 解析；空/非法 → **null**）。元素为写入侧原样透传对象，"
						+ "本服务只读取首元素的 label_id / label_name",
				example = "[{\"label_id\":1,\"label_name\":\"示例标签\"}]",
				nullable = true)
		public List<ReservationFrontCanRightsLabelDoc> label_infos;

		@Schema(description = "权益状态（**查询已限定 valid，恒 valid**）", example = "valid", allowableValues = {"valid"})
		public String status;

		@Schema(description = "限次类型（1 不限次 / 2 限次；可 null）", example = "2", nullable = true)
		public Integer is_not_limit_num;

		@Schema(
				description = "是否有效（end_time ≥ now；限次卡还要求 total_num > total_consum_num）。"
						+ "**本列表已剔除 false，故恒 true**",
				example = "true")
		public Boolean is_valid;

		@Schema(
				description = "剩余次数：**is_not_limit_num=1（不限次）→ -1**；否则 total_num - total_consum_num（可为负）",
				example = "7")
		public Long total_surplus_num;

		@Schema(description = "**条件键**：首标签 ID（label_infos 首元素 label_id 非 null 时追加）", example = "1")
		public Object label_id;

		@Schema(description = "**条件键**：首标签名（label_infos 首元素 label_name 非 null 时追加）", example = "示例标签")
		public String label_name;
	}

	/** label_infos 元素：写入侧原样透传，本服务只消费 label_id / label_name。 */
	@Schema(name = "ReservationFrontCanRightsLabel", description = "权益标签（DB JSON 原样透传）")
	public static class ReservationFrontCanRightsLabelDoc {

		@Schema(description = "标签 ID（本服务据此追加行级 label_id）", example = "1")
		public Object label_id;

		@Schema(description = "标签名（本服务据此追加行级 label_name）", example = "示例标签")
		public String label_name;
	}
}